import json
import time
import random
import math
import signal
import sys
import argparse
import requests
import paho.mqtt.client as mqtt
from datetime import datetime

class Drone:
    def __init__(self, uav_config, mission_route):
        self.uavId = uav_config["uavId"]
        self.uavModel = uav_config["uavModel"]
        self.missionId = uav_config["missionId"]
        self.battery = uav_config["initialBattery"]
        self.speed = uav_config["speed"]
        self.status = "NORMAL"
        
        # 初始化任务路径
        self.mission_route = mission_route
        self.waypoints = sorted(mission_route["waypoints"], key=lambda x: x["order"])
        self.current_waypoint_index = 0
        
        # 初始位置设为第一个航点
        first_waypoint = self.waypoints[0]
        self.lng = first_waypoint["lng"]
        self.lat = first_waypoint["lat"]
        self.alt = first_waypoint["alt"]
        
        # 计算初始航向角（指向第二个航点）
        if len(self.waypoints) > 1:
            next_waypoint = self.waypoints[1]
            self.heading = self.calculate_heading(self.lat, self.lng, next_waypoint["lat"], next_waypoint["lng"])
        else:
            self.heading = 0
        
        # 记录开始时间
        self.start_timestamp = time.time()
    
    def calculate_heading(self, lat1, lng1, lat2, lng2):
        """计算两个点之间的航向角"""
        d_lng = lng2 - lng1
        d_lat = lat2 - lat1
        heading = math.atan2(d_lng, d_lat) * (180 / math.pi)
        if heading < 0:
            heading += 360
        return heading
    
    def calculate_distance(self, lat1, lng1, lat2, lng2):
        """计算两个点之间的距离（米）"""
        # 地球半径约为6371000米
        R = 6371000.0
        lat1_rad = math.radians(lat1)
        lng1_rad = math.radians(lng1)
        lat2_rad = math.radians(lat2)
        lng2_rad = math.radians(lng2)
        
        d_lat = lat2_rad - lat1_rad
        d_lng = lng2_rad - lng1_rad
        
        a = math.sin(d_lat / 2)**2 + math.cos(lat1_rad) * math.cos(lat2_rad) * math.sin(d_lng / 2)**2
        c = 2 * math.atan2(math.sqrt(a), math.sqrt(1 - a))
        distance = R * c
        
        return distance
    
    def update(self):
        # 检查是否到达当前航点
        if self.current_waypoint_index < len(self.waypoints):
            current_waypoint = self.waypoints[self.current_waypoint_index]
            distance_to_waypoint = self.calculate_distance(self.lat, self.lng, current_waypoint["lat"], current_waypoint["lng"])
            
            if distance_to_waypoint <= self.speed:
                # 到达航点，移动到下一个
                self.lng = current_waypoint["lng"]
                self.lat = current_waypoint["lat"]
                self.alt = current_waypoint["alt"]
                
                # 移动到下一个航点
                self.current_waypoint_index += 1
                
                # 计算新的航向角
                if self.current_waypoint_index < len(self.waypoints):
                    next_waypoint = self.waypoints[self.current_waypoint_index]
                    self.heading = self.calculate_heading(self.lat, self.lng, next_waypoint["lat"], next_waypoint["lng"])
                else:
                    # 任务完成
                    self.speed = 0
                    self.status = "COMPLETED"
            else:
                # 向当前航点移动
                # 计算移动距离
                distance = self.speed  # 每秒移动的距离（米）
                # 将距离转换为经纬度变化
                delta_lat = distance / 6371000.0 * (180 / math.pi)
                delta_lng = distance / (6371000.0 * math.cos(self.lat * math.pi / 180)) * (180 / math.pi)
                
                # 根据航向角计算新位置
                self.lng += delta_lng * math.sin(math.radians(self.heading))
                self.lat += delta_lat * math.cos(math.radians(self.heading))
                
                # 逐渐调整高度到目标高度
                current_waypoint = self.waypoints[self.current_waypoint_index]
                if abs(self.alt - current_waypoint["alt"]) > 1:
                    if self.alt < current_waypoint["alt"]:
                        self.alt += 1  # 上升
                    else:
                        self.alt -= 1  # 下降
                else:
                    self.alt = current_waypoint["alt"]
        
        # 更新电池电量
        if self.speed > 0:
            self.battery -= 0.1  # 每秒消耗0.1%电量
        if self.battery < 0:
            self.battery = 0
        
        # 更新状态
        if self.battery < 20:
            self.status = "WARNING"
        elif self.status != "COMPLETED":
            self.status = "NORMAL"
    
    def get_data(self):
        return {
            "uavId": self.uavId,
            "timestamp": int(time.time() * 1000),
            "lng": round(self.lng, 6),
            "lat": round(self.lat, 6),
            "alt": round(self.alt, 1),
            "speed": round(self.speed, 1),
            "heading": round(self.heading, 1),
            "battery": round(self.battery, 1),
            "status": self.status
        }

# 全局变量用于存储MQTT客户端
mqtt_clients = []

def signal_handler(sig, frame):
    print("Exiting...")
    # 停止所有MQTT客户端
    for client in mqtt_clients:
        if client:
            try:
                client.loop_stop()
                client.disconnect()
            except Exception as e:
                print(f"Error closing MQTT client: {e}")
    print("All MQTT connections closed")
    sys.exit(0)

def main():
    global mqtt_clients
    mqtt_clients = []  # 重置全局变量
    
    parser = argparse.ArgumentParser(description="Drone simulation script")
    parser.add_argument("--broker", default="localhost", help="MQTT broker address")
    parser.add_argument("--port", type=int, default=1883, help="MQTT broker port")
    parser.add_argument("--topic", default="drone", help="MQTT topic prefix")
    parser.add_argument("--interval", type=float, default=1.0, help="Update interval in seconds")
    parser.add_argument("--uav-config", default="uav_config.json", help="UAV configuration file")
    parser.add_argument("--mission-config", default="mission_routes.json", help="Mission routes configuration file")
    parser.add_argument("--no-mqtt", action="store_true", help="Disable MQTT publishing, only output to console")
    parser.add_argument("--api-endpoint", default="http://localhost:8080/api/monitoring/drone-status", help="API endpoint for sending drone status")
    parser.add_argument("--use-api", action="store_true", help="Send data to API endpoint instead of MQTT")
    
    args = parser.parse_args()
    
    # 注册信号处理
    signal.signal(signal.SIGINT, signal_handler)
    
    # 读取配置文件
    try:
        with open(args.uav_config, 'r', encoding='utf-8') as f:
            uav_configs = json.load(f)
        
        with open(args.mission_config, 'r', encoding='utf-8') as f:
            mission_routes = json.load(f)
    except FileNotFoundError as e:
        print(f"Error: {e}")
        sys.exit(1)
    except json.JSONDecodeError as e:
        print(f"Error parsing JSON: {e}")
        sys.exit(1)
    
    # 创建任务ID到任务路径的映射
    mission_map = {mission['missionId']: mission for mission in mission_routes}
    
    # 创建无人机实例
    drones = []
    
    # MQTT连接回调
    def on_connect(client, userdata, flags, rc):
        if rc == 0:
            print(f"MQTT connected for {userdata['uavId']}")
        else:
            print(f"MQTT connection failed for {userdata['uavId']}: {rc}")
    
    for uav_config in uav_configs:
        mission_id = uav_config['missionId']
        if mission_id not in mission_map:
            print(f"Error: Mission {mission_id} not found in mission routes")
            continue
        mission_route = mission_map[mission_id]
        drone = Drone(uav_config, mission_route)
        drones.append(drone)
        
        # 创建MQTT客户端
        client = mqtt.Client(client_id=f"drone-{drone.uavId}")
        client.user_data_set({"uavId": drone.uavId})
        client.on_connect = on_connect
        
        # 连接到MQTT broker
        try:
            client.connect(args.broker, args.port, 60)
            client.loop_start()  # 启动后台线程处理MQTT通信
            mqtt_clients.append(client)
            print(f"MQTT client created for {drone.uavId}")
        except Exception as e:
            print(f"Error creating MQTT client for {drone.uavId}: {e}")
            mqtt_clients.append(None)
    
    if not drones:
        print("Error: No valid drones created")
        sys.exit(1)
    
    # 输出模拟信息
    if args.use_api:
        print(f"Simulating {len(drones)} drones...")
        print(f"Sending data to API endpoint at {args.api_endpoint}")
    else:
        print(f"Simulating {len(drones)} drones in no-API mode...")
        print("Only outputting to console, no API messages will be sent")
    
    print("Press Ctrl+C to exit")
    
    try:
        while True:
            for i, drone in enumerate(drones):
                drone.update()
                data = drone.get_data()
                
                # 发送API请求（如果启用）
                if args.use_api:
                    try:
                        response = requests.post(args.api_endpoint, json=data, timeout=1)
                        if response.status_code == 200:
                            if int(time.time()) % 5 == 0:
                                print(f"API sent: {drone.uavId} - Status: {response.status_code}")
                    except Exception as e:
                        if int(time.time()) % 5 == 0:
                            print(f"API error: {e}")
                # 发送MQTT消息（如果启用）
                elif not args.no_mqtt:
                    client = mqtt_clients[i]
                    if client:
                        topic = f"{args.topic}/{drone.uavId}"
                        payload = json.dumps(data)
                        try:
                            result = client.publish(topic, payload, qos=1)
                            if result.rc == mqtt.MQTT_ERR_SUCCESS:
                                if int(time.time()) % 5 == 0:
                                    print(f"MQTT published: {drone.uavId} to {topic}")
                            else:
                                if int(time.time()) % 5 == 0:
                                    print(f"MQTT publish failed: {drone.uavId} - {result.rc}")
                        except Exception as e:
                            if int(time.time()) % 5 == 0:
                                print(f"MQTT error: {e}")
                
                # 每5秒打印一次状态
                if int(time.time()) % 5 == 0:
                    print(f"{drone.uavId}: Lat={data['lat']}, Lng={data['lng']}, Alt={data['alt']}, Battery={data['battery']}%, Status={data['status']}")
            time.sleep(args.interval)
    except KeyboardInterrupt:
        signal_handler(None, None)

if __name__ == "__main__":
    main()
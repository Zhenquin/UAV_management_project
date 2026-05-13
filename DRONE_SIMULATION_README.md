# 无人机模拟脚本运行说明

## 功能说明

本脚本用于模拟多架无人机的飞行状态，并通过MQTT协议将数据上报到指定的MQTT broker。

## 技术参数

- **传输协议**：MQTT（基于paho-mqtt库）
- **数据格式**：JSON
- **上报频率**：默认1Hz（每秒一次，支持配置）
- **模拟逻辑**：
  - 初始位置：在指定经纬度范围内随机生成
  - 动态运动：基于速度和航向角进行平滑移动
  - 状态变化：电池电量递减，低于20%时标记为WARNING
  - 并发支持：可配置模拟的无人机数量

## 数据格式

```json
{
  "uavId": "UAV-888",         // 无人机唯一标识
  "timestamp": 1712574000,    // 毫秒级时间戳
  "lng": 115.823,             // 经度 (支持6位小数)
  "lat": 28.654,              // 纬度 (支持6位小数)
  "alt": 150.5,               // 高度 (米)
  "speed": 12.5,              // 速度 (m/s)
  "heading": 90,              // 航向角 (0-360)
  "battery": 85,              // 电量百分比
  "status": "NORMAL"          // 状态: NORMAL, WARNING, ALARM
}
```

## 配置与运行

### 1. 安装依赖

```bash
pip install -r requirements.txt
```

### 2. 运行脚本

#### 基本运行（默认参数）

```bash
python drone_simulation.py
```

默认配置：
- MQTT Broker: localhost:1883
- 模拟无人机数量: 5
- 上报间隔: 1秒
- 基础经纬度: 115.823, 28.654

#### 自定义配置

```bash
python drone_simulation.py --broker <MQTT broker地址> --port <端口> --count <无人机数量> --interval <上报间隔>
```

**参数说明**：
- `--broker`: MQTT broker地址（默认：localhost）
- `--port`: MQTT broker端口（默认：1883）
- `--topic`: MQTT topic前缀（默认：drone）
- `--count`: 模拟的无人机数量（默认：5）
- `--interval`: 上报间隔（秒，默认：1.0）
- `--base-lng`: 基础经度（默认：115.823）
- `--base-lat`: 基础纬度（默认：28.654）

### 3. 示例

模拟10架无人机，上报到本地MQTT broker：

```bash
python drone_simulation.py --count 10
```

模拟3架无人机，上报到远程MQTT broker：

```bash
python drone_simulation.py --broker 192.168.1.100 --port 1883 --count 3
```

## 退出机制

- 按 `Ctrl+C` 可以优雅退出脚本
- 退出前会自动关闭所有MQTT连接

## 注意事项

1. 确保MQTT broker服务已启动并可访问
2. 脚本会为每架无人机创建一个独立的MQTT客户端
3. 数据会发布到 `{topic}/{uavId}` 格式的topic中
4. 每5秒会在控制台打印一次无人机状态信息
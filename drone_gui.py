import tkinter as tk
from tkinter import ttk, messagebox, filedialog
import json
import subprocess
import threading
import os

class DroneGUI:
    def __init__(self, root):
        self.root = root
        self.root.title("无人机模拟器配置工具")
        self.root.geometry("1000x750")
        self.root.resizable(True, True)
        
        # 设置样式
        self.style = ttk.Style()
        
        # 定义主题颜色
        self.primary_color = "#3498db"  # 主蓝色
        self.secondary_color = "#2ecc71"  # 辅助绿色
        self.accent_color = "#e74c3c"  # 强调红色
        self.bg_color = "#f8f9fa"  # 背景色
        self.text_color = "#333333"  # 文本色
        self.light_gray = "#e9ecef"  # 浅灰色
        self.dark_gray = "#6c757d"  # 深灰色
        
        # 配置样式
        self.style.configure("TFrame", background=self.bg_color)
        self.style.configure("TLabel", background=self.bg_color, font=("微软雅黑", 10), foreground="#333333")  # 固定为深灰色，确保可读性
        self.style.configure("TButton", font=("微软雅黑", 10), padding=6, foreground="#333333")
        self.style.configure("TNotebook", background=self.bg_color)
        self.style.configure("TNotebook.Tab", font=("微软雅黑", 10), padding=[15, 5])
        self.style.map("TNotebook.Tab", background=[("selected", self.primary_color), ("!selected", self.light_gray)])
        self.style.map("TNotebook.Tab", foreground=[("selected", "#333333"), ("!selected", "#333333")])
        
        # 配置按钮样式
        self.style.configure("Primary.TButton", background=self.primary_color, foreground="#333333")
        self.style.map("Primary.TButton", background=[("active", "#2980b9")])
        
        self.style.configure("Secondary.TButton", background=self.secondary_color, foreground="#333333")
        self.style.map("Secondary.TButton", background=[("active", "#27ae60")])
        
        self.style.configure("Danger.TButton", background=self.accent_color, foreground="#333333")
        self.style.map("Danger.TButton", background=[("active", "#c0392b")])
        
        # 配置标签框架样式
        self.style.configure("TLabelframe", background=self.bg_color, borderwidth=1, relief="flat")
        self.style.configure("TLabelframe.Label", background=self.bg_color, font=("微软雅黑", 11, "bold"), foreground="#333333")
        
        # 配置输入框样式
        self.style.configure("TEntry", font=("微软雅黑", 10), foreground="#333333", fieldbackground="white")
        
        # 配置下拉框样式
        self.style.configure("TCombobox", font=("微软雅黑", 10), foreground="#333333")
        self.style.map("TCombobox", fieldbackground=[("readonly", "white")])
        
        # 创建标签页
        self.notebook = ttk.Notebook(root)
        self.notebook.pack(fill=tk.BOTH, expand=True, padx=10, pady=10)
        
        # 无人机配置标签页
        self.uav_frame = ttk.Frame(self.notebook)
        self.notebook.add(self.uav_frame, text="无人机配置")
        
        # 任务配置标签页
        self.mission_frame = ttk.Frame(self.notebook)
        self.notebook.add(self.mission_frame, text="任务配置")
        
        # 模拟控制标签页
        self.control_frame = ttk.Frame(self.notebook)
        self.notebook.add(self.control_frame, text="模拟控制")
        
        self.setup_uav_tab()
        self.setup_mission_tab()
        self.setup_control_tab()
        
        # 存储数据
        self.uav_list = []
        self.mission_list = []
        
        # 加载现有配置
        self.load_existing_configs()
    
    def setup_uav_tab(self):
        """设置无人机配置标签页"""
        # 左侧：无人机列表
        left_frame = ttk.Frame(self.uav_frame, padding=10)
        left_frame.pack(side=tk.LEFT, fill=tk.BOTH, expand=True, padx=5, pady=5)
        
        # 标题
        title_frame = ttk.Frame(left_frame)
        title_frame.pack(fill=tk.X, pady=5)
        ttk.Label(title_frame, text="无人机列表", font=("微软雅黑", 12, "bold")).pack(anchor=tk.W)
        
        # 列表框
        listbox_frame = ttk.Frame(left_frame, borderwidth=1, relief="groove")
        listbox_frame.pack(fill=tk.BOTH, expand=True, pady=5)
        self.uav_listbox = tk.Listbox(
            listbox_frame, 
            height=15, 
            font=("微软雅黑", 10),
            bg="white",
            fg="#333333",  # 固定为深灰色
            selectbackground=self.primary_color,
            selectforeground="white",
            bd=0,
            highlightthickness=0
        )
        self.uav_listbox.pack(fill=tk.BOTH, expand=True)
        self.uav_listbox.bind('<<ListboxSelect>>', self.on_uav_select)
        
        # 滚动条
        scrollbar = ttk.Scrollbar(listbox_frame, command=self.uav_listbox.yview)
        scrollbar.pack(side=tk.RIGHT, fill=tk.Y)
        self.uav_listbox.config(yscrollcommand=scrollbar.set)
        
        # 按钮框架
        btn_frame = ttk.Frame(left_frame)
        btn_frame.pack(fill=tk.X, pady=5)
        
        ttk.Button(btn_frame, text="添加", command=self.add_uav, style="Primary.TButton").pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        ttk.Button(btn_frame, text="删除", command=self.delete_uav, style="Danger.TButton").pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        ttk.Button(btn_frame, text="清空", command=self.clear_uavs).pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        
        # 右侧：无人机详情编辑
        right_frame = ttk.Frame(self.uav_frame, padding=10)
        right_frame.pack(side=tk.RIGHT, fill=tk.BOTH, expand=True, padx=5, pady=5)
        
        # 标题
        title_frame = ttk.Frame(right_frame)
        title_frame.pack(fill=tk.X, pady=5)
        ttk.Label(title_frame, text="无人机详情", font=("微软雅黑", 12, "bold")).pack(anchor=tk.W)
        
        # 表单框架
        form_frame = ttk.Frame(right_frame, padding=15, borderwidth=1, relief="groove")
        form_frame.pack(fill=tk.BOTH, expand=True, pady=5)
        
        # 无人机ID
        ttk.Label(form_frame, text="无人机ID:", font=("微软雅黑", 10, "bold")).grid(row=0, column=0, sticky=tk.W, pady=8, padx=10)
        self.uav_id_var = tk.StringVar()
        entry = ttk.Entry(form_frame, textvariable=self.uav_id_var, width=40)
        entry.grid(row=0, column=1, sticky=tk.W, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        # 无人机型号
        ttk.Label(form_frame, text="无人机型号:", font=("微软雅黑", 10, "bold")).grid(row=1, column=0, sticky=tk.W, pady=8, padx=10)
        self.uav_model_var = tk.StringVar()
        entry = ttk.Entry(form_frame, textvariable=self.uav_model_var, width=40)
        entry.grid(row=1, column=1, sticky=tk.W, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        # 任务ID
        ttk.Label(form_frame, text="任务ID:", font= ("微软雅黑", 10, "bold")).grid(row=2, column=0, sticky=tk.W, pady=8, padx=10)
        self.uav_mission_id_var = tk.StringVar()
        entry = ttk.Entry(form_frame, textvariable=self.uav_mission_id_var, width=40)
        entry.grid(row=2, column=1, sticky=tk.W, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        # 初始电量
        ttk.Label(form_frame, text="初始电量(%):", font=("微软雅黑", 10, "bold")).grid(row=3, column=0, sticky=tk.W, pady=8, padx=10)
        self.initial_battery_var = tk.StringVar(value="100")
        entry = ttk.Entry(form_frame, textvariable=self.initial_battery_var, width=40)
        entry.grid(row=3, column=1, sticky=tk.W, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        # 速度
        ttk.Label(form_frame, text="速度(m/s):", font=("微软雅黑", 10, "bold")).grid(row=4, column=0, sticky=tk.W, pady=8, padx=10)
        self.speed_var = tk.StringVar(value="10.5")
        entry = ttk.Entry(form_frame, textvariable=self.speed_var, width=40)
        entry.grid(row=4, column=1, sticky=tk.W, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        # 按钮框架
        button_frame = ttk.Frame(right_frame)
        button_frame.pack(fill=tk.X, pady=10)
        
        # 保存按钮
        ttk.Button(button_frame, text="保存无人机", command=self.save_uav, style="Primary.TButton").pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        
        # 保存到文件按钮
        ttk.Button(button_frame, text="保存到 uav_config.json", command=self.save_uav_config, style="Secondary.TButton").pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
    
    def setup_mission_tab(self):
        """设置任务配置标签页"""
        # 左侧：任务列表
        left_frame = ttk.Frame(self.mission_frame, padding=10)
        left_frame.pack(side=tk.LEFT, fill=tk.BOTH, expand=True, padx=5, pady=5)
        
        # 标题
        title_frame = ttk.Frame(left_frame)
        title_frame.pack(fill=tk.X, pady=5)
        ttk.Label(title_frame, text="任务列表", font=("微软雅黑", 12, "bold")).pack(anchor=tk.W)
        
        # 列表框
        listbox_frame = ttk.Frame(left_frame, borderwidth=1, relief="groove")
        listbox_frame.pack(fill=tk.BOTH, expand=True, pady=5)
        self.mission_listbox = tk.Listbox(
            listbox_frame, 
            height=10, 
            font=("微软雅黑", 10),
            bg="white",
            fg="#333333",  # 固定为深灰色
            selectbackground=self.primary_color,
            selectforeground="white",
            bd=0,
            highlightthickness=0
        )
        self.mission_listbox.pack(fill=tk.BOTH, expand=True)
        self.mission_listbox.bind('<<ListboxSelect>>', self.on_mission_select)
        
        # 滚动条
        scrollbar = ttk.Scrollbar(listbox_frame, command=self.mission_listbox.yview)
        scrollbar.pack(side=tk.RIGHT, fill=tk.Y)
        self.mission_listbox.config(yscrollcommand=scrollbar.set)
        
        # 按钮框架
        btn_frame = ttk.Frame(left_frame)
        btn_frame.pack(fill=tk.X, pady=5)
        
        ttk.Button(btn_frame, text="添加任务", command=self.add_mission, style="Primary.TButton").pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        ttk.Button(btn_frame, text="删除任务", command=self.delete_mission, style="Danger.TButton").pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        ttk.Button(btn_frame, text="清空任务", command=self.clear_missions).pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        
        # 右侧：任务详情编辑
        right_frame = ttk.Frame(self.mission_frame, padding=10)
        right_frame.pack(side=tk.RIGHT, fill=tk.BOTH, expand=True, padx=5, pady=5)
        
        # 任务详情部分
        mission_detail_frame = ttk.Frame(right_frame)
        mission_detail_frame.pack(fill=tk.X, pady=5)
        ttk.Label(mission_detail_frame, text="任务详情", font=("微软雅黑", 12, "bold")).pack(anchor=tk.W)
        
        # 任务表单框架
        form_frame = ttk.Frame(right_frame, padding=15, borderwidth=1, relief="groove")
        form_frame.pack(fill=tk.X, pady=5)
        
        # 任务ID
        ttk.Label(form_frame, text="任务ID:", font=("微软雅黑", 10, "bold")).grid(row=0, column=0, sticky=tk.W, pady=8, padx=10)
        self.mission_id_var = tk.StringVar()
        entry = ttk.Entry(form_frame, textvariable=self.mission_id_var, width=40)
        entry.grid(row=0, column=1, sticky=tk.W, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        # 任务名称
        ttk.Label(form_frame, text="任务名称:", font=("微软雅黑", 10, "bold")).grid(row=1, column=0, sticky=tk.W, pady=8, padx=10)
        self.mission_name_var = tk.StringVar()
        entry = ttk.Entry(form_frame, textvariable=self.mission_name_var, width=40)
        entry.grid(row=1, column=1, sticky=tk.W, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        # 保存任务按钮
        btn_frame = ttk.Frame(form_frame)
        btn_frame.grid(row=2, column=0, columnspan=2, pady=10, padx=10, sticky=tk.W)
        ttk.Button(btn_frame, text="保存任务", command=self.save_mission, style="Primary.TButton").pack(fill=tk.X, expand=True)
        
        # 航点部分
        waypoint_frame = ttk.Frame(right_frame)
        waypoint_frame.pack(fill=tk.BOTH, expand=True, pady=5)
        ttk.Label(waypoint_frame, text="航点列表", font=("微软雅黑", 12, "bold")).pack(anchor=tk.W, pady=5)
        
        # 航点列表框
        listbox_frame = ttk.Frame(waypoint_frame, borderwidth=1, relief="groove")
        listbox_frame.pack(fill=tk.BOTH, expand=True, pady=5)
        self.waypoint_listbox = tk.Listbox(
            listbox_frame, 
            height=8, 
            font=("微软雅黑", 10),
            bg="white",
            fg="#333333",  # 固定为深灰色
            selectbackground=self.primary_color,
            selectforeground="white",
            bd=0,
            highlightthickness=0
        )
        self.waypoint_listbox.pack(fill=tk.BOTH, expand=True)
        
        # 滚动条
        scrollbar = ttk.Scrollbar(listbox_frame, command=self.waypoint_listbox.yview)
        scrollbar.pack(side=tk.RIGHT, fill=tk.Y)
        self.waypoint_listbox.config(yscrollcommand=scrollbar.set)
        
        # 航点按钮
        waypoint_btn_frame = ttk.Frame(waypoint_frame)
        waypoint_btn_frame.pack(fill=tk.X, pady=5)
        
        ttk.Button(waypoint_btn_frame, text="添加航点", command=self.add_waypoint, style="Primary.TButton").pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        ttk.Button(waypoint_btn_frame, text="删除航点", command=self.delete_waypoint, style="Danger.TButton").pack(side=tk.LEFT, padx=5, fill=tk.X, expand=True)
        
        # 航点编辑框架
        waypoint_edit_frame = ttk.Frame(waypoint_frame, padding=15, borderwidth=1, relief="groove")
        waypoint_edit_frame.pack(fill=tk.X, pady=5)
        
        # 航点编辑表单
        form_grid = ttk.Frame(waypoint_edit_frame)
        form_grid.pack(fill=tk.X)
        
        ttk.Label(form_grid, text="经度:", font=("微软雅黑", 10, "bold")).grid(row=0, column=0, sticky=tk.W, pady=8, padx=5)
        self.waypoint_lng_var = tk.StringVar()
        entry = ttk.Entry(form_grid, textvariable=self.waypoint_lng_var, width=15)
        entry.grid(row=0, column=1, pady=8, padx=5)
        entry.configure(font=("微软雅黑", 10))
        
        ttk.Label(form_grid, text="纬度:", font=("微软雅黑", 10, "bold")).grid(row=0, column=2, sticky=tk.W, pady=8, padx=5)
        self.waypoint_lat_var = tk.StringVar()
        entry = ttk.Entry(form_grid, textvariable=self.waypoint_lat_var, width=15)
        entry.grid(row=0, column=3, pady=8, padx=5)
        entry.configure(font=("微软雅黑", 10))
        
        ttk.Label(form_grid, text="高度:", font=("微软雅黑", 10, "bold")).grid(row=0, column=4, sticky=tk.W, pady=8, padx=5)
        self.waypoint_alt_var = tk.StringVar(value="50.0")
        entry = ttk.Entry(form_grid, textvariable=self.waypoint_alt_var, width=10)
        entry.grid(row=0, column=5, pady=8, padx=5)
        entry.configure(font=("微软雅黑", 10))
        
        ttk.Label(form_grid, text="动作:", font=("微软雅黑", 10, "bold")).grid(row=1, column=0, sticky=tk.W, pady=8, padx=5)
        self.waypoint_action_var = tk.StringVar(value="WAYPOINT")
        action_combo = ttk.Combobox(
            form_grid, 
            textvariable=self.waypoint_action_var, 
            values=["TAKEOFF", "WAYPOINT", "HOVER", "PHOTO", "LAND"], 
            width=12
        )
        action_combo.grid(row=1, column=1, columnspan=2, pady=8, padx=5)
        action_combo.configure(font=("微软雅黑", 10))
        
        # 保存航点按钮
        btn_frame = ttk.Frame(waypoint_edit_frame)
        btn_frame.pack(fill=tk.X, pady=10)
        ttk.Button(btn_frame, text="保存航点", command=self.save_waypoint, style="Secondary.TButton").pack(fill=tk.X, expand=True)
        
        # 保存到文件按钮
        save_frame = ttk.Frame(right_frame)
        save_frame.pack(fill=tk.X, pady=10)
        ttk.Button(save_frame, text="保存到 mission_routes.json", command=self.save_mission_config, style="Primary.TButton").pack(fill=tk.X, expand=True)
    
    def setup_control_tab(self):
        """设置模拟控制标签页"""
        # 主容器
        main_frame = ttk.Frame(self.control_frame, padding=10)
        main_frame.pack(fill=tk.BOTH, expand=True)
        
        # MQTT配置框架
        mqtt_frame = ttk.LabelFrame(main_frame, text="MQTT配置", padding=15)
        mqtt_frame.pack(fill=tk.X, pady=10)
        
        # MQTT配置网格
        mqtt_grid = ttk.Frame(mqtt_frame)
        mqtt_grid.pack(fill=tk.X, padx=5, pady=5)
        
        ttk.Label(mqtt_grid, text="Broker地址:", font=("微软雅黑", 10, "bold")).grid(row=0, column=0, sticky=tk.W, pady=8, padx=10)
        self.broker_var = tk.StringVar(value="localhost")
        entry = ttk.Entry(mqtt_grid, textvariable=self.broker_var, width=25)
        entry.grid(row=0, column=1, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        ttk.Label(mqtt_grid, text="端口:", font=("微软雅黑", 10, "bold")).grid(row=0, column=2, sticky=tk.W, pady=8, padx=10)
        self.port_var = tk.StringVar(value="1883")
        entry = ttk.Entry(mqtt_grid, textvariable=self.port_var, width=12)
        entry.grid(row=0, column=3, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        ttk.Label(mqtt_grid, text="Topic前缀:", font=("微软雅黑", 10, "bold")).grid(row=1, column=0, sticky=tk.W, pady=8, padx=10)
        self.topic_var = tk.StringVar(value="drone")
        entry = ttk.Entry(mqtt_grid, textvariable=self.topic_var, width=25)
        entry.grid(row=1, column=1, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        
        ttk.Label(mqtt_grid, text="上报间隔(秒):", font=('微软雅黑', 10, 'bold')).grid(row=1, column=2, sticky=tk.W, pady=8, padx=10)
        self.interval_var = tk.StringVar(value="1.0")
        entry = ttk.Entry(mqtt_grid, textvariable=self.interval_var, width=12)
        entry.grid(row=1, column=3, pady=8, padx=10)
        entry.configure(font=('微软雅黑', 10))
        
        # 禁用MQTT选项
        self.no_mqtt_var = tk.BooleanVar()
        ttk.Checkbutton(mqtt_grid, text="禁用 MQTT（仅控制台输出）", variable=self.no_mqtt_var).grid(row=2, column=0, columnspan=4, sticky=tk.W, pady=8, padx=10)
        
        # API配置
        ttk.Label(mqtt_grid, text="API端点:", font=('微软雅黑', 10, 'bold')).grid(row=3, column=0, sticky=tk.W, pady=8, padx=10)
        self.api_endpoint_var = tk.StringVar(value="http://localhost:8080/api/monitoring/drone-status")
        entry = ttk.Entry(mqtt_grid, textvariable=self.api_endpoint_var, width=50)
        entry.grid(row=3, column=1, columnspan=3, pady=8, padx=10)
        entry.configure(font=('微软雅黑', 10))
        
        # 使用API选项
        self.use_api_var = tk.BooleanVar()
        ttk.Checkbutton(mqtt_grid, text="使用API替代MQTT", variable=self.use_api_var).grid(row=4, column=0, columnspan=4, sticky=tk.W, pady=8, padx=10)
        
        # 配置文件框架
        config_frame = ttk.LabelFrame(main_frame, text="配置文件", padding=15)
        config_frame.pack(fill=tk.X, pady=10)
        
        # 配置文件网格
        config_grid = ttk.Frame(config_frame)
        config_grid.pack(fill=tk.X, padx=5, pady=5)
        
        ttk.Label(config_grid, text="无人机配置:", font=("微软雅黑", 10, "bold")).grid(row=0, column=0, sticky=tk.W, pady=8, padx=10)
        self.uav_config_path_var = tk.StringVar(value="uav_config.json")
        entry = ttk.Entry(config_grid, textvariable=self.uav_config_path_var, width=50)
        entry.grid(row=0, column=1, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        ttk.Button(config_grid, text="浏览", command=lambda: self.browse_file(self.uav_config_path_var), style="Secondary.TButton").grid(row=0, column=2, pady=8, padx=10)
        
        ttk.Label(config_grid, text="任务配置:", font=("微软雅黑", 10, "bold")).grid(row=1, column=0, sticky=tk.W, pady=8, padx=10)
        self.mission_config_path_var = tk.StringVar(value="mission_routes.json")
        entry = ttk.Entry(config_grid, textvariable=self.mission_config_path_var, width=50)
        entry.grid(row=1, column=1, pady=8, padx=10)
        entry.configure(font=("微软雅黑", 10))
        ttk.Button(config_grid, text="浏览", command=lambda: self.browse_file(self.mission_config_path_var), style="Secondary.TButton").grid(row=1, column=2, pady=8, padx=10)
        
        # 控制按钮框架
        control_btn_frame = ttk.Frame(main_frame)
        control_btn_frame.pack(fill=tk.X, pady=20)
        
        btn_container = ttk.Frame(control_btn_frame)
        btn_container.pack(fill=tk.X, padx=10)
        
        self.start_btn = ttk.Button(btn_container, text="启动模拟", command=self.start_simulation, style="Primary.TButton")
        self.start_btn.pack(side=tk.LEFT, padx=10, fill=tk.X, expand=True)
        
        self.stop_btn = ttk.Button(btn_container, text="停止模拟", command=self.stop_simulation, state=tk.DISABLED, style="Danger.TButton")
        self.stop_btn.pack(side=tk.LEFT, padx=10, fill=tk.X, expand=True)
        
        ttk.Button(btn_container, text="生成示例配置", command=self.generate_sample_configs, style="Secondary.TButton").pack(side=tk.LEFT, padx=10, fill=tk.X, expand=True)
        
        # 日志输出
        log_frame = ttk.LabelFrame(main_frame, text="运行日志", padding=15)
        log_frame.pack(fill=tk.BOTH, expand=True, pady=10)
        
        # 日志文本框
        log_container = ttk.Frame(log_frame, borderwidth=1, relief="groove")
        log_container.pack(fill=tk.BOTH, expand=True)
        
        self.log_text = tk.Text(
            log_container, 
            height=15, 
            font=("Consolas", 9),
            bg="white",
            fg="#333333",  # 固定为深灰色
            bd=0,
            highlightthickness=0
        )
        self.log_text.pack(fill=tk.BOTH, expand=True, side=tk.LEFT)
        
        scrollbar = ttk.Scrollbar(log_container, command=self.log_text.yview)
        scrollbar.pack(side=tk.RIGHT, fill=tk.Y)
        self.log_text.config(yscrollcommand=scrollbar.set)
        
        self.simulation_process = None
    
    def browse_file(self, var):
        """浏览文件"""
        filename = filedialog.askopenfilename(filetypes=[("JSON files", "*.json"), ("All files", "*.*")])
        if filename:
            var.set(filename)
    
    def load_existing_configs(self):
        """加载现有配置"""
        try:
            if os.path.exists("uav_config.json"):
                with open("uav_config.json", "r", encoding="utf-8") as f:
                    self.uav_list = json.load(f)
                self.update_uav_listbox()
        except Exception as e:
            self.log(f"加载无人机配置失败: {e}")
        
        try:
            if os.path.exists("mission_routes.json"):
                with open("mission_routes.json", "r", encoding="utf-8") as f:
                    self.mission_list = json.load(f)
                self.update_mission_listbox()
        except Exception as e:
            self.log(f"加载任务配置失败: {e}")
    
    def update_uav_listbox(self):
        """更新无人机列表框"""
        self.uav_listbox.delete(0, tk.END)
        for uav in self.uav_list:
            self.uav_listbox.insert(tk.END, f"{uav['uavId']} - {uav['uavModel']}")
    
    def update_mission_listbox(self):
        """更新任务列表框"""
        self.mission_listbox.delete(0, tk.END)
        for mission in self.mission_list:
            self.mission_listbox.insert(tk.END, f"{mission['missionId']} - {mission['missionName']}")
    
    def on_uav_select(self, event):
        """无人机选择事件"""
        selection = self.uav_listbox.curselection()
        if selection:
            index = selection[0]
            if index < len(self.uav_list):
                uav = self.uav_list[index]
                self.uav_id_var.set(uav.get("uavId", ""))
                self.uav_model_var.set(uav.get("uavModel", ""))
                self.uav_mission_id_var.set(uav.get("missionId", ""))
                self.initial_battery_var.set(str(uav.get("initialBattery", 100)))
                self.speed_var.set(str(uav.get("speed", 10.5)))
    
    def on_mission_select(self, event):
        """任务选择事件"""
        selection = self.mission_listbox.curselection()
        if selection:
            index = selection[0]
            if index < len(self.mission_list):
                mission = self.mission_list[index]
                self.mission_id_var.set(mission.get("missionId", ""))
                self.mission_name_var.set(mission.get("missionName", ""))
                self.update_waypoint_listbox(mission.get("waypoints", []))
    
    def update_waypoint_listbox(self, waypoints):
        """更新航点列表框"""
        self.waypoint_listbox.delete(0, tk.END)
        for wp in waypoints:
            self.waypoint_listbox.insert(tk.END, f"{wp['order']}: ({wp['lng']}, {wp['lat']}, {wp['alt']}m) - {wp['action']}")
    
    def add_uav(self):
        """添加无人机"""
        self.uav_id_var.set(f"UAV-{len(self.uav_list) + 1:03d}")
        self.uav_model_var.set("DJI-M300-RTK")
        self.uav_mission_id_var.set("")
        self.initial_battery_var.set("100")
        self.speed_var.set("10.5")
    
    def delete_uav(self):
        """删除无人机"""
        selection = self.uav_listbox.curselection()
        if selection:
            index = selection[0]
            del self.uav_list[index]
            self.update_uav_listbox()
    
    def clear_uavs(self):
        """清空无人机列表"""
        self.uav_list.clear()
        self.update_uav_listbox()
    
    def save_uav(self):
        """保存无人机"""
        try:
            uav = {
                "uavId": self.uav_id_var.get(),
                "uavModel": self.uav_model_var.get(),
                "missionId": self.uav_mission_id_var.get(),
                "initialBattery": int(self.initial_battery_var.get()),
                "speed": float(self.speed_var.get())
            }
            
            # 检查是否已存在
            existing_index = None
            for i, existing_uav in enumerate(self.uav_list):
                if existing_uav["uavId"] == uav["uavId"]:
                    existing_index = i
                    break
            
            if existing_index is not None:
                self.uav_list[existing_index] = uav
            else:
                self.uav_list.append(uav)
            
            self.update_uav_listbox()
            messagebox.showinfo("成功", "无人机已保存")
        except Exception as e:
            messagebox.showerror("错误", f"保存失败: {e}")
    
    def save_uav_config(self):
        """保存无人机配置到文件"""
        try:
            with open("uav_config.json", "w", encoding="utf-8") as f:
                json.dump(self.uav_list, f, ensure_ascii=False, indent=2)
            messagebox.showinfo("成功", "无人机配置已保存到 uav_config.json")
        except Exception as e:
            messagebox.showerror("错误", f"保存失败: {e}")
    
    def add_mission(self):
        """添加任务"""
        self.mission_id_var.set(f"MISSION-{len(self.mission_list) + 1:03d}")
        self.mission_name_var.set("新任务")
        self.waypoint_listbox.delete(0, tk.END)
    
    def delete_mission(self):
        """删除任务"""
        selection = self.mission_listbox.curselection()
        if selection:
            index = selection[0]
            del self.mission_list[index]
            self.update_mission_listbox()
    
    def clear_missions(self):
        """清空任务列表"""
        self.mission_list.clear()
        self.update_mission_listbox()
    
    def save_mission(self):
        """保存任务"""
        try:
            selection = self.mission_listbox.curselection()
            waypoints = []
            
            # 获取当前任务的航点
            if selection:
                index = selection[0]
                if index < len(self.mission_list):
                    waypoints = self.mission_list[index].get("waypoints", [])
            
            mission = {
                "missionId": self.mission_id_var.get(),
                "missionName": self.mission_name_var.get(),
                "waypoints": waypoints
            }
            
            # 检查是否已存在
            existing_index = None
            for i, existing_mission in enumerate(self.mission_list):
                if existing_mission["missionId"] == mission["missionId"]:
                    existing_index = i
                    break
            
            if existing_index is not None:
                self.mission_list[existing_index] = mission
            else:
                self.mission_list.append(mission)
            
            self.update_mission_listbox()
            messagebox.showinfo("成功", "任务已保存")
        except Exception as e:
            messagebox.showerror("错误", f"保存失败: {e}")
    
    def add_waypoint(self):
        """添加航点"""
        self.waypoint_lng_var.set("115.823451")
        self.waypoint_lat_var.set("28.654123")
        self.waypoint_alt_var.set("50.0")
        self.waypoint_action_var.set("WAYPOINT")
    
    def delete_waypoint(self):
        """删除航点"""
        selection = self.waypoint_listbox.curselection()
        if selection:
            mission_selection = self.mission_listbox.curselection()
            if mission_selection:
                mission_index = mission_selection[0]
                waypoint_index = selection[0]
                if mission_index < len(self.mission_list):
                    del self.mission_list[mission_index]["waypoints"][waypoint_index]
                    # 重新排序
                    for i, wp in enumerate(self.mission_list[mission_index]["waypoints"]):
                        wp["order"] = i + 1
                    self.update_waypoint_listbox(self.mission_list[mission_index]["waypoints"])
    
    def save_waypoint(self):
        """保存航点"""
        try:
            mission_selection = self.mission_listbox.curselection()
            if not mission_selection:
                messagebox.showwarning("警告", "请先选择一个任务")
                return
            
            mission_index = mission_selection[0]
            if mission_index >= len(self.mission_list):
                return
            
            waypoint = {
                "order": len(self.mission_list[mission_index].get("waypoints", [])) + 1,
                "lng": float(self.waypoint_lng_var.get()),
                "lat": float(self.waypoint_lat_var.get()),
                "alt": float(self.waypoint_alt_var.get()),
                "action": self.waypoint_action_var.get()
            }
            
            if "waypoints" not in self.mission_list[mission_index]:
                self.mission_list[mission_index]["waypoints"] = []
            
            self.mission_list[mission_index]["waypoints"].append(waypoint)
            self.update_waypoint_listbox(self.mission_list[mission_index]["waypoints"])
            messagebox.showinfo("成功", "航点已添加")
        except Exception as e:
            messagebox.showerror("错误", f"保存失败: {e}")
    
    def save_mission_config(self):
        """保存任务配置到文件"""
        try:
            with open("mission_routes.json", "w", encoding="utf-8") as f:
                json.dump(self.mission_list, f, ensure_ascii=False, indent=2)
            messagebox.showinfo("成功", "任务配置已保存到 mission_routes.json")
        except Exception as e:
            messagebox.showerror("错误", f"保存失败: {e}")
    
    def generate_sample_configs(self):
        """生成示例配置"""
        sample_uavs = [
            {
                "uavId": "UAV-ALPHA-001",
                "uavModel": "DJI-M300-RTK",
                "missionId": "MISSION-2026-001",
                "initialBattery": 100,
                "speed": 10.5
            },
            {
                "uavId": "UAV-BETA-002",
                "uavModel": "FPV-CUSTOM-X",
                "missionId": "MISSION-2026-002",
                "initialBattery": 95,
                "speed": 15.0
            }
        ]
        
        sample_missions = [
            {
                "missionId": "MISSION-2026-001",
                "missionName": "南昌航空大学校区巡检",
                "waypoints": [
                    {"order": 1, "lng": 115.823451, "lat": 28.654123, "alt": 50.0, "action": "TAKEOFF"},
                    {"order": 2, "lng": 115.825678, "lat": 28.656789, "alt": 80.0, "action": "HOVER"},
                    {"order": 3, "lng": 115.828912, "lat": 28.659012, "alt": 80.0, "action": "WAYPOINT"},
                    {"order": 4, "lng": 115.831234, "lat": 28.652345, "alt": 40.0, "action": "LAND"}
                ]
            },
            {
                "missionId": "MISSION-2026-002",
                "missionName": "高新开发区电力巡检",
                "waypoints": [
                    {"order": 1, "lng": 115.901234, "lat": 28.681234, "alt": 0.0, "action": "TAKEOFF"},
                    {"order": 2, "lng": 115.905678, "lat": 28.685678, "alt": 100.0, "action": "WAYPOINT"},
                    {"order": 3, "lng": 115.910912, "lat": 28.689012, "alt": 100.0, "action": "PHOTO"},
                    {"order": 4, "lng": 115.915234, "lat": 28.682345, "alt": 0.0, "action": "LAND"}
                ]
            }
        ]
        
        self.uav_list = sample_uavs
        self.mission_list = sample_missions
        self.update_uav_listbox()
        self.update_mission_listbox()
        
        # 保存到文件
        self.save_uav_config()
        self.save_mission_config()
        
        messagebox.showinfo("成功", "示例配置已生成并保存")
    
    def log(self, message):
        """添加日志"""
        import datetime
        timestamp = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        self.log_text.insert(tk.END, f"[{timestamp}] {message}\n")
        self.log_text.see(tk.END)
    
    def start_simulation(self):
        """启动模拟"""
        if not self.uav_list:
            messagebox.showwarning("警告", "请先配置无人机")
            return
        
        if not self.mission_list:
            messagebox.showwarning("警告", "请先配置任务")
            return
        
        # 保存配置
        self.save_uav_config()
        self.save_mission_config()
        
        # 构建命令
        cmd = [
            "python", "drone_simulation.py",
            "--broker", self.broker_var.get(),
            "--port", self.port_var.get(),
            "--topic", self.topic_var.get(),
            "--interval", self.interval_var.get(),
            "--uav-config", self.uav_config_path_var.get(),
            "--mission-config", self.mission_config_path_var.get()
        ]
        
        # 添加API相关参数
        if self.use_api_var.get():
            cmd.append("--use-api")
            cmd.append("--api-endpoint")
            cmd.append(self.api_endpoint_var.get())
        elif self.no_mqtt_var.get():
            cmd.append("--no-mqtt")
        
        self.log(f"启动模拟: {' '.join(cmd)}")
        
        try:
            # 启动进程
            self.simulation_process = subprocess.Popen(
                cmd,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                text=True,
                bufsize=1,
                universal_newlines=True
            )
            
            # 启动线程读取输出
            threading.Thread(target=self.read_output, daemon=True).start()
            
            self.start_btn.config(state=tk.DISABLED)
            self.stop_btn.config(state=tk.NORMAL)
            self.log("模拟已启动")
        except Exception as e:
            messagebox.showerror("错误", f"启动失败: {e}")
            self.log(f"启动失败: {e}")
    
    def read_output(self):
        """读取模拟进程输出"""
        if self.simulation_process:
            for line in iter(self.simulation_process.stdout.readline, ''):
                if line:
                    self.root.after(0, lambda l=line: self.log(l.strip()))
            self.simulation_process.stdout.close()
            self.simulation_process.wait()
            self.root.after(0, self.simulation_finished)
    
    def simulation_finished(self):
        """模拟结束处理"""
        self.start_btn.config(state=tk.NORMAL)
        self.stop_btn.config(state=tk.DISABLED)
        self.simulation_process = None
        self.log("模拟已结束")
    
    def stop_simulation(self):
        """停止模拟"""
        if self.simulation_process:
            self.simulation_process.terminate()
            self.log("正在停止模拟...")

if __name__ == "__main__":
    root = tk.Tk()
    app = DroneGUI(root)
    root.mainloop()
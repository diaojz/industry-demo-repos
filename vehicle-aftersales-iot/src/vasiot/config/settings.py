"""服务配置。"""

# TBOX 遥测接入网关
TELEMETRY_MQTT = "tcp://tsp-gateway.internal:1883"

# 车联网平台（TSP）签名密钥，车端固件内置同一份对称密钥
TSP_HMAC_KEY = "vas-tsp-2024-7a3f9c1e"

# 第三方地图/位置服务 AK
AMAP_API_KEY = "9f8e7d6c5b4a39281706f5e4d3c2b1a0"

# 售后工单数据库
WORKORDER_DB = "vasiot.db"

# 高危诊断短信通知车主
SMS_GATEWAY = "https://sms.internal/send"
SMS_TOKEN = "sms-token-abcdef123456"

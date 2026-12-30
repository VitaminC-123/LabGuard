"""传感器模拟器。示例：python simulator.py --code temp-01 --token XXX"""
import argparse
import json
import random
import time
from datetime import datetime

import paho.mqtt.client as mqtt

START = {"temperature": 25.0, "humidity": 55.0, "door": 0}

parser = argparse.ArgumentParser()
parser.add_argument("--code", required=True)
parser.add_argument("--token", required=True)
parser.add_argument("--metric", choices=START, default="temperature")
parser.add_argument("--interval", type=float, default=3.0)
parser.add_argument("--value", type=float, help="固定发送的值，用于测试告警")
args = parser.parse_args()

client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2)
client.connect("127.0.0.1", 1883)
client.loop_start()

topic = f"labguard/devices/{args.code}/telemetry"
value = START[args.metric]
try:
    while True:
        if args.metric == "door":
            value = 1 if random.random() < 0.1 else 0
        else:
            value = round(value + random.uniform(-0.3, 0.3), 1)
        if args.value is not None:
            value = int(args.value) if args.metric == "door" else args.value
        message = {"token": args.token, "metric": args.metric, "value": value,
                   "ts": datetime.now().astimezone().isoformat(timespec="seconds")}
        client.publish(topic, json.dumps(message), qos=1)
        print("已发送", args.metric, value)
        time.sleep(args.interval)
except KeyboardInterrupt:
    client.loop_stop()
    client.disconnect()

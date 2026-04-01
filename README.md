# 🌊 Smart Biofloc Monitoring System (IoT + Firebase + Android)

## 📌 Overview
This project monitors water quality in biofloc fish farming using IoT sensors and displays real-time data in an Android app.

---

## 🚀 Features
- Real-time monitoring (pH, TDS, Turbidity, Ammonia, CO, Temperature, Humidity)
- Firebase cloud storage
- Android app dashboard + graphs + history
- Buzzer alert system

---

## 🛠️ Hardware Used
- Arduino Uno
- ESP8266
- pH Sensor (SEN0161)
- TDS Sensor (SEN0244)
- Turbidity Sensor (SEN0189)
- MQ-135 (Ammonia)
- MQ-7 (CO)
- DS18B20
- DHT11

---

## 📡 System Architecture
Arduino → ESP8266 → Firebase → Android App

---

## 📱 App Features
- Dashboard (Live Data)
- Graphs (Analysis)
- History Logs
- Alerts

---

## 🔥 Firebase Structure
biofloc
├── latest
└── data


---

## 📊 Sample Output

{"ph":5.3,"tds":42,...}


---

## 👩‍💻 Developed By
Anjali Kanna

---

## ⭐ Future Improvements
- AI prediction
- SMS alerts
- Auto control system
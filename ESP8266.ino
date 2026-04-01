#include <ESP8266WiFi.h>
#include <ESP8266HTTPClient.h>
#include <WiFiClientSecureBearSSL.h>
#include <time.h>
#define WIFI_SSID "hmmm"
#define WIFI_PASSWORD "hyhyhyhy"
#define FIREBASE_HISTORY "https://biofloc-app-3ac15-default-rtdb.asia-southeast1.firebasedatabase.app/biofloc/data.json"
#define FIREBASE_LATEST "https://biofloc-app-3ac15-default-rtdb.asia-southeast1.firebasedatabase.app/biofloc/latest.json"
String readData() {
  String data = "";
  if (Serial.available()) {
    char c = Serial.read();
    if (c == '<') {
      while (true) {
        if (Serial.available()) {
          char ch = Serial.read();
          if (ch == '>') break;
          data += ch;
        }
      }
    }
  }
  return data;
}
void setup() {
  Serial.begin(115200);
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connecting WiFi");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print(".");
    delay(500);
  }
  Serial.println("\nWiFi Connected");
  configTime(0, 0, "pool.ntp.org", "time.nist.gov");
  while (time(nullptr) < 100000) {
    delay(500);
  }
  Serial.println("Time synced");
}
void loop() {
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("Reconnecting WiFi...");
    WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
    delay(2000);
    return;
  }
  String jsonData = readData();
  if (jsonData.length() == 0) return;
  Serial.println("Received: " + jsonData);
  if (!jsonData.startsWith("{") || !jsonData.endsWith("}")) {
    Serial.println("❌ Corrupted JSON skipped");
    return;
  }
  time_t now = time(nullptr);
  String finalJson = jsonData;
  finalJson.remove(finalJson.length() - 1);
  finalJson += ",\"timestamp\":" + String(now * 1000) + "}";
  Serial.println("Sending: " + finalJson);
  std::unique_ptr<BearSSL::WiFiClientSecure> client(new BearSSL::WiFiClientSecure);
  client->setInsecure();
  HTTPClient https;
  if (https.begin(*client, FIREBASE_HISTORY)) {
    https.addHeader("Content-Type", "application/json");
    int httpCode = https.POST(finalJson);
    if (httpCode > 0) {
      Serial.println("✅ History saved");
    } else {
      Serial.println("❌ History error");
    }
    https.end();
  }
  delay(500);
  if (https.begin(*client, FIREBASE_LATEST)) {
    https.addHeader("Content-Type", "application/json");
    int httpCode = https.PUT(finalJson);
    if (httpCode > 0) {
      Serial.println("✅ Latest updated");
    } else {
      Serial.println("❌ Latest error");
    }
    https.end();
  }
  delay(10000);
}
#include <SoftwareSerial.h>
#include <OneWire.h>
#include <DallasTemperature.h>
#include <DHT.h>
SoftwareSerial espSerial(10, 11); // RX, TX
#define DHTPIN 3
#define DHTTYPE DHT11
DHT dht(DHTPIN, DHTTYPE);
#define ONE_WIRE_BUS 2
OneWire oneWire(ONE_WIRE_BUS);
DallasTemperature sensors(&oneWire);
#define BUZZER_PIN 7
void setup() {
  Serial.begin(9600);
  espSerial.begin(115200);
  dht.begin();
  sensors.begin();
  pinMode(BUZZER_PIN, OUTPUT);
  digitalWrite(BUZZER_PIN, LOW);
  Serial.println("System Started...");
}
void loop() {
  float ph = analogRead(A0) * (14.0 / 1023.0);
  float tds = analogRead(A1);
  float turbidity = analogRead(A2);
  float ammonia = analogRead(A3);
  float co = analogRead(A4);
  sensors.requestTemperatures();
  float waterTemp = sensors.getTempCByIndex(0);
  float humidity = dht.readHumidity();
  float temp = dht.readTemperature();
  if (isnan(humidity) || isnan(temp)) return;
  String data = "{";
  data += "\"ph\":" + String(ph, 2) + ",";
  data += "\"tds\":" + String(tds, 2) + ",";
  data += "\"turbidity\":" + String(turbidity, 2) + ",";
  data += "\"ammonia\":" + String(ammonia, 2) + ",";
  data += "\"co\":" + String(co, 2) + ",";
  data += "\"waterTemp\":" + String(waterTemp, 2) + ",";
  data += "\"humidity\":" + String(humidity, 2) + ",";
  data += "\"externalTemp\":" + String(temp, 2);
  data += "}";
  espSerial.print("<");
  espSerial.print(data);
  espSerial.println(">");
  Serial.println(data);
  if (ph < 6.5 || ph > 8.5 || turbidity > 600 || ammonia > 400 ||
      tds > 800 || co > 300 || waterTemp > 35 || humidity > 80 || temp > 40) {
    digitalWrite(BUZZER_PIN, HIGH);
  } else {
    digitalWrite(BUZZER_PIN, LOW);
  }
  delay(10000);
}
# Weather Information System
### Using Java HTTP Request & Response | OpenWeatherMap API

---

## Project Structure

```
simplejavaaaa/
├── src/
│   └── WeatherApp.java       ← Main source file
├── lib/
│   └── json-20240303.jar     ← JSON library (you download this)
├── .vscode/
│   └── settings.json         ← VS Code Java config
└── README.md
```

---

## Step-by-Step Setup in VS Code

### Step 1 — Install Requirements
- Install [VS Code](https://code.visualstudio.com/)
- Install [Java JDK 11+](https://adoptium.net/)
- Install VS Code Extension: **Extension Pack for Java** (by Microsoft)

### Step 2 — Get a Free API Key
1. Go to https://openweathermap.org/api
2. Click **Sign Up** and create a free account
3. Go to **API Keys** tab in your dashboard
4. Copy your API key
5. Open `src/WeatherApp.java` and replace:
   ```java
   private static final String API_KEY = "your_api_key_here";
   ```
   with your actual key:
   ```java
   private static final String API_KEY = "abc123youractualkey";
   ```
   > Note: New API keys take up to 10 minutes to activate.

### Step 3 — Download the JSON Library JAR
1. Go to: https://mvnrepository.com/artifact/org.json/json/20240303
2. Click **jar** to download `json-20240303.jar`
3. Place the downloaded `.jar` file inside the `lib/` folder of this project

### Step 4 — Run the Project
- Open the project folder in VS Code: `File → Open Folder`
- Open `src/WeatherApp.java`
- Click the **Run** button (▶) at the top right, OR
- Open Terminal and run:
  ```
  javac -cp lib\json-20240303.jar src\WeatherApp.java -d out
  java -cp out;lib\json-20240303.jar WeatherApp
  ```

---

## How It Works — Concept Explanation

### 1. HTTP Request
When you enter a city name, the program builds a URL like:
```
https://api.openweathermap.org/data/2.5/weather?q=London&appid=YOUR_KEY&units=metric
```
`HttpURLConnection` opens a TCP connection to the API server and sends an **HTTP GET request** — just like your browser does when you visit a website.

### 2. HTTP Response
The server sends back:
- A **status code** (200 = success, 404 = not found, 401 = unauthorized)
- A **response body** containing weather data in JSON format

`BufferedReader` reads the response body line by line into a String.

### 3. JSON Parsing
The raw response looks like this:
```json
{
  "name": "London",
  "sys": { "country": "GB" },
  "main": { "temp": 15.2, "humidity": 72 },
  "wind": { "speed": 4.1 },
  "weather": [{ "description": "light rain" }]
}
```
`JSONObject` from the `org.json` library lets us extract each value by its key name.

---

## Sample Output

```
Enter city name: Mumbai

========================================
  Weather Information: Mumbai, IN
========================================
  Temperature  : 31.4 °C
  Humidity     : 78 %
  Wind Speed   : 5.2 m/s
  Condition    : Haze
========================================
```

### Error Scenarios
```
Enter city name: xyzabc
Error: City "xyzabc" not found. Please check the spelling.
```
```
Enter city name: London
Network Error: Please check your internet connection.
```

---

## Classes & Methods Used (for Viva)

| Class / Method | Purpose |
|---|---|
| `HttpURLConnection` | Opens HTTP connection and sends GET request |
| `URL` | Parses and holds the API endpoint URL |
| `BufferedReader` | Reads the response body efficiently line by line |
| `InputStreamReader` | Converts raw byte stream from server to characters |
| `Scanner` | Reads city name input from the console |
| `JSONObject` | Parses JSON string and extracts values by key |
| `getResponseCode()` | Returns HTTP status code (200, 404, 401, etc.) |
| `getInputStream()` | Gets the response body stream from the server |

---

## Viva Questions & Answers

**Q: What is an HTTP GET request?**
A: A GET request asks the server to send data. No data is sent in the body — parameters go in the URL.

**Q: What does response code 200 mean?**
A: It means the request was successful and the server returned the requested data.

**Q: Why do we use BufferedReader instead of reading directly?**
A: BufferedReader reads data in chunks (buffered), which is faster and more efficient than reading one character at a time.

**Q: What is JSON?**
A: JSON (JavaScript Object Notation) is a lightweight text format used to exchange data between a server and a client. It uses key-value pairs.

**Q: What is an API?**
A: An API (Application Programming Interface) is a service that lets your program communicate with another system — here, OpenWeatherMap's servers — to get data.

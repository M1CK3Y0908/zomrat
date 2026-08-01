const fs = require('fs');
let c = fs.readFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/auth/WebClient.java', 'utf8');

c = c.replace(/\(HttpURLConnection\) url\.openConnection\(\)/g, 'createConnection(url)');
c = c.replace(/\(HttpURLConnection\) syncUrl\.openConnection\(\)/g, 'createConnection(syncUrl)');

let helper = `    private static HttpURLConnection createConnection(URL url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        return conn;
    }

    public static String login`;
c = c.replace('public static String login', helper);
fs.writeFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/auth/WebClient.java', c, 'utf8');

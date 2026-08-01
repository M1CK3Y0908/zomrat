const fs = require('fs');
let c = fs.readFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/auth/WebClient.java', 'utf8');

c = c.replace(/public static final String API_BASE = "https:\/\/arc\.yuzaki\.xyz\/api";/g, 
`    public static final String API_BASE;
    static {
        String enc = "==QawF2LwADMzozNwEjL3IjMukzMy4iN1EzLvoDc0RHa";
        API_BASE = new String(java.util.Base64.getDecoder().decode(new StringBuilder(enc).reverse().toString()));
    }`);

fs.writeFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/auth/WebClient.java', c, 'utf8');

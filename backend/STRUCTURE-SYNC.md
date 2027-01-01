# सुरक्षित ऐप संरचना Sync

यह API केवल `app.role:admin` के अंतर्गत उपलब्ध है:

`PUT /api/v1/apps/{app}/structure`

## व्यवहार

- `server_id` वाले स्क्रीन और ब्लॉक उसी ऐप के भीतर अपडेट होते हैं।
- बिना `server_id` वाले स्क्रीन/ब्लॉक नए बनते हैं।
- हर स्क्रीन और ब्लॉक के लिए `client_key` अनिवार्य है। Response का `sync_map` इन keys को स्थायी server IDs से जोड़ता है।
- Request में न भेजे गए पुराने स्क्रीन/ब्लॉक हटाए नहीं जाते।
- इस endpoint में कोई Form Entry delete नहीं होती।
- जिस ब्लॉक में Form Entries मौजूद हैं, उसका `type` बदलने पर 422 मिलता है।
- गलत ऐप के स्क्रीन/ब्लॉक ID देने पर lookup विफल होता है; cross-app update नहीं होता।
- पूरी प्रक्रिया DB transaction में होती है और Audit Log बनता है। एक ही ऐप के एक साथ आने वाले Sync अनुरोध row lock के जरिए क्रमबद्ध किए जाते हैं।
- सामान्य screen/block delete API भी अब saved Form Entries वाले स्क्रीन या ब्लॉक को HTTP 409 के साथ रोकती है, ताकि cascade delete से रिकॉर्ड न मिटें।

## Request का संक्षिप्त उदाहरण

```json
{
  "name": "Demo App",
  "category": "शिक्षा",
  "theme": "ocean",
  "navigation_style": "bottom",
  "screens": [
    {
      "client_key": "local-screen-1",
      "server_id": 12,
      "title": "होम",
      "intro": "परिचय",
      "position": 0,
      "is_home": true,
      "blocks": [
        {
          "client_key": "local-block-1",
          "server_id": 34,
          "title": "पाठ",
          "type": "lesson",
          "body": "पाठ सामग्री",
          "position": 0,
          "settings": {}
        }
      ]
    }
  ]
}
```

Response में `data` के साथ `sync_map.screens` और `sync_map.blocks` लौटते हैं। Builder को इन IDs को स्थानीय प्रोजेक्ट में सहेजना चाहिए ताकि अगले Sync में नई कॉपी न बने।

## सीमाएँ

यह non-destructive upsert है, पूर्ण mirror sync नहीं। स्थानीय रूप से हटाए गए स्क्रीन/ब्लॉक सर्वर पर बने रहते हैं। तस्वीरें और स्थानीय Form Entries इस endpoint से अपलोड नहीं होतीं। Laravel runtime, DB migration और authorization/feature tests वास्तविक सर्वर पर चलाए बिना इसे production-ready न मानें।

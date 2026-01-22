package at.htlwels.webserver;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

//This class stores all data for a valid HTTP 1.1 response
public class HTTPResponse {
   private final String httpVersion = "HTTP/1.1";
   private String responseCode;
   private String responseMessage;
   private Map<String, String> params = new HashMap<>();
   private byte[] data;

   public HTTPResponse(){
      // add default parameters to HTTP header
      addParameter("Date", ZonedDateTime.now(ZoneId.of("UTC")).format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss O")));
      addParameter("Content-Type", "text/html");
   }

   public byte[] getData() {
      return data;
   }

   public void setData(byte[] data) {
      this.data = data;
   }

   public void setResponseCode(int code){
      responseCode = String.valueOf(code);
      switch (code){
         case 200:
            responseMessage = "OK";
            break;
         case 400:
            responseMessage = "Bad Request";
            break;
         case 403:
            responseMessage = "Forbidden";
            break;
         case 404:
            responseMessage = "Not found";
            break;
         case 405:
            responseMessage = "Method not allowed";
            break;
         case 500:
            responseMessage = "Internal Server Error";
            break;
         case 505:
            responseMessage = "HTTP Version Not Supported";
            break;
      }
   }

   public void setContentType(String url) {
      String fileExtension;
      String type;

      if (url.contains(".") && url.lastIndexOf(".") != 0){
         fileExtension = url.substring(url.lastIndexOf(".") + 1);

         switch (fileExtension) {
            case "html":
            case "htm":
               type = "text/html";
               break;
            case "css":
               type = "text/css";
               break;
            case "js":
               type = "application/javascript";
               break;
            case "jpg":
               type = "image/jpeg";
               break;
            default:
               type = "text/plain";
               break;
         }
         addParameter("Content-Type", type);
      }
   }

   private void addParameter(String key, String value){
      params.put(key, value);
   }

   // builds and returns the final HTTP header
   public String createHeader() {
      StringBuilder header = new StringBuilder();

      // Build first line of HTTP header - e.g.: HTTP/1.1 200 OK
      header.append(httpVersion + " " + responseCode + " " + responseMessage + "\r\n");

      // add content length as parameter to HTTP header
      addParameter("Content-Length", String.valueOf(data.length));

      // add all parameters to HTTP header - e.g. Content-Length: 834
      for (Map.Entry<String, String> entry : params.entrySet())
         header.append(entry.getKey() + ": " + entry.getValue() + "\r\n");

      // add final new line at the end of the HTTP header
      header.append("\r\n");

      // finally convert HTTP header to String
      return header.toString();
   }
}
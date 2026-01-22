package at.htlwels.webserver;

import java.io.*;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ClientHandler implements Runnable {
	private final Socket clientSocket;
	private final String wwwRoot;

	public ClientHandler(Socket clientSocket, String wwwRoot) {
		this.clientSocket = clientSocket;
		this.wwwRoot = wwwRoot;
	}

	@Override
	public void run() {
			try(	BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
					OutputStream os = clientSocket.getOutputStream()){

				//to store GET parameters
				Map<String, String> queryParams = new HashMap<>();

				// read HTTP request from Client
				String httpRequest = reader.readLine();

				//prepare HTTP response
				HTTPResponse response = new HTTPResponse();

				//split HTTP request
				String[] parts = new String[0];

				if(httpRequest != null)
					parts = httpRequest.split(" ");

				if ( parts.length != 3) { // 400 Bad request
					response.setResponseCode(400);
				} else {
					String method = parts[0].toUpperCase();
					String url = parts[1];
					String version = parts[2];

					if(url.equals("/"))
						url = wwwRoot + "/index.html";
					else
						url = wwwRoot + url;

					if (method.equals("GET")) {
						// parse query string (GET parameters)
						String path = url;
						int qIndex = url.indexOf('?');
						if (qIndex >= 0) {
							path = url.substring(0, qIndex);
							String query = url.substring(qIndex + 1);
							for (String pair : query.split("&")) {
								if (pair.isEmpty()) continue;
								int eq = pair.indexOf('=');
								String key = eq >= 0 ? pair.substring(0, eq) : pair;
								String value = eq >= 0 ? pair.substring(eq + 1) : "";
								//key = URLDecoder.decode(key, StandardCharsets.UTF_8);
								//value = URLDecoder.decode(value, StandardCharsets.UTF_8);
								queryParams.put(key, value);
							}
						}

						if (version.equalsIgnoreCase("HTTP/1.1")) {
							response.setContentType(path);
							File myFile = new File(path);
							try( FileInputStream inputStream = new FileInputStream(myFile)) {
								byte[] byteArray = new byte[(int) myFile.length()];
								inputStream.read(byteArray);
								response.setData(byteArray);
								//file loaded done & OK
								response.setResponseCode(200);
							}
							catch (IOException io) {
								response.setResponseCode(500);
							}
						} else // 505 HTTP Version not supported
							response.setResponseCode(505);
					} else // 405 Method not allowed
						response.setResponseCode(405);
				}

				String params;

				System.out.println("[Clienthandler] =============================== HTTP-REQUEST START ===============================");
				System.out.println(httpRequest);
				// read all parameters from client & write to console
				Map<String, String> clientParams = new HashMap<>();
				while ((params = reader.readLine()) != null && (params.length() > 0)) {
					clientParams.put(params.split(":")[0], params.split(":")[1]);
					System.out.println(params);
				}
				System.out.println("[Clienthandler] =============================== HTTP-REQUEST END===============================");

				// print parsed query parameters
				if (!queryParams.isEmpty()) {
					System.out.println("[Clienthandler] Parsed GET parameters:");
					for (Map.Entry<String, String> e : queryParams.entrySet()) {
						System.out.println(e.getKey() + " = " + e.getValue());
					}
				}

				System.out.println("[Clienthandler] =============================== HTTP-RESPONSE BEGIN ===============================");
				String header = response.createHeader();
				System.out.println(header);
				os.write(header.getBytes());
				System.out.println("--- Content follows here ---");
				os.write(response.getData());
				System.out.println("[Clienthandler] =============================== HTTP-RESPONSE END ===============================");
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				clientSocket.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		System.out.println("[Clienthandler] finished");
	}
}
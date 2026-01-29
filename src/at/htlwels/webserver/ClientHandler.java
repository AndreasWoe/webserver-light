package at.htlwels.webserver;

import java.io.*;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class ClientHandler implements Runnable {
	private final Socket clientSocket;
	private final List<Integer> database;
	private final ReentrantLock lock;

	public ClientHandler(Socket clientSocket, List database, ReentrantLock lock) {
		this.clientSocket = clientSocket;
		this.database = database;
		this.lock = lock;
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

				if (parts.length != 3) { // 400 Bad request
					response.setResponseCode(400);
				}
				else {
					String method = parts[0].toUpperCase();
					String url = parts[1];
					System.out.println("[ClientHandler] browser requests URL: " + url);
					String version = parts[2];

					if (method.equals("GET")) {
						// parse query string (GET parameters)
						int qIndex = url.indexOf('?');
						if (qIndex >= 0) {
							String query = url.substring(qIndex + 1);
							for (String pair : query.split("&")) {
								if (pair.isEmpty()) continue;
								int eq = pair.indexOf('=');
								String key = eq >= 0 ? pair.substring(0, eq) : pair;
								String value = eq >= 0 ? pair.substring(eq + 1) : "";
								queryParams.put(key, value);
							}
						}

						if (version.equalsIgnoreCase("HTTP/1.1")) {
							response.setContentType("default.html");
							byte[] data = new byte[0];
							if(url.contains("get.html")) {
								StringBuilder sb = new StringBuilder();

								sb.append("<!DOCTYPE html>");
								sb.append("<html>");
								sb.append("<body>");
								sb.append("<h1>Data Visualization</h1>");
								for(Integer value : this.database) {
									sb.append(value + "<br>");
								}

								sb.append("</body>");
								sb.append("</html>");

								data = sb.toString().getBytes(StandardCharsets.UTF_8);
								response.setData(data);
							}
							else if(url.contains("set.html")) {
								StringBuilder sb = new StringBuilder();
								sb.append("<!DOCTYPE html>");
								sb.append("<html>");
								sb.append("<body>");
								sb.append("<h1>Database Insert</h1>");

								if(queryParams.containsKey("value")) {
									try {
										lock.lock();
										Integer value = Integer.parseInt(queryParams.get("value"));
										this.database.add(value);
										sb.append("<p>Inserted value: " + value + "</p>");
									}
									finally {
										lock.unlock();
									}
								}

								sb.append("</body>");
								sb.append("</html>");

								data = sb.toString().getBytes(StandardCharsets.UTF_8);

							}
							else if(url.contains("favicon.ico")) {
								url = "./www" + url;
								response.setContentType(url);
								File myFile = new File(url);
								try( FileInputStream inputStream = new FileInputStream(myFile)) {
									data = new byte[(int) myFile.length()];
									inputStream.read(data);
									response.setData(data);
									//file loaded done & OK
									response.setResponseCode(200);
								}
								catch (IOException io) {
									response.setResponseCode(500);
								}
							}
							response.setData(data);
							//OK
							response.setResponseCode(200);
						} else // 505 HTTP Version not supported
							response.setResponseCode(505);
					} else // 405 Method not allowed
						response.setResponseCode(405);

					// read all parameters from client (...and dump them)
					String params;
					Map<String, String> clientParams = new HashMap<>();
					while ((params = reader.readLine()) != null && (params.length() > 0)) {
						clientParams.put(params.split(":")[0], params.split(":")[1]);
					}

					// send HTTP response to client
					String header = response.createHeader();
					os.write(header.getBytes());
					os.write(response.getData());
				}
			} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				clientSocket.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}
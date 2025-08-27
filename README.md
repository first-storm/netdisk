# WebIO Net Disk

WebIO is a lightweight network disk built with Spring Boot. It provides simple endpoints and a minimal web UI for uploading, listing and downloading files from a configurable directory on the server.

## Features
- Upload one or more files and record the uploader's `uid` in a `upload.json` metadata file.
- Download files directly from the storage path.
- List files and directories with their type and size.

## Configuration
The storage location and other server settings are controlled through `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

file:
  path: E:/test/
```
Adjust the `file.path` to point to a writable folder on your system before running the application.

## Building and Running
1. Ensure Java 8 and Maven are installed.
2. Start the application:
   ```bash
   mvn spring-boot:run
   ```
3. Alternatively, build an executable JAR:
   ```bash
   mvn package
   java -jar target/webio-0.0.1-SNAPSHOT.jar
   ```
4. Open `http://localhost:8080` in your browser to access the web UI located at `src/main/resources/static/index.html`.

## REST Endpoints
- `POST /upload` – upload files (parameters: `files`, `uid`, optional `subdir`).
- `GET /download` – download a file (parameters: `filename`, optional `subdir`).
- `GET /list` – list the contents of a directory (parameter: optional `subdir`).

## Testing
Run unit tests with:
```bash
mvn test
```

## License
This project is provided for educational purposes and does not include a specific license.


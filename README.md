<div align="center">

# 📁 Marvellous FTP Server & Client

**A multi-threaded FTP-style file transfer system built with Java TCP sockets**

![Java](https://img.shields.io/badge/Java-8%2B-orange?logo=openjdk&logoColor=white)
![Protocol](https://img.shields.io/badge/Protocol-TCP-blue)
![Port](https://img.shields.io/badge/Port-9000-green)
![Type](https://img.shields.io/badge/Project-Learning-lightgrey)

</div>

---

## 📖 About

One server handles many clients at the same time (one thread per client). A command-line client lets you upload, download and manage files on the server, with a built-in man-page style `HELP`.

## ✨ Features

- 👥 Multi-client server using threads
- ⬆️⬇️ Upload and download of any file type (binary safe)
- 🗂️ File management: list, exists, size, info, rename, delete
- 📚 Man-page style `HELP` and `HELP <COMMAND>`
- 🙈 Server hides its own `.java` and `.class` files from clients
- 🔢 Thread-safe client counter using `AtomicInteger`

## 📂 Project Structure

```
├── Server.java   # Multi-threaded server
├── Client.java   # Command-line client
└── README.md
```

## ⚙️ Requirements

- Java JDK 8 or later
- Two terminal windows

## 🚀 How to Run

> ⚠️ Run the server and the client from **different folders**. The server reads and writes files in its own working directory.

**1. Start the server**

```bash
javac Server.java
java Server
```

**2. Start the client** (in another terminal and folder)

```bash
javac Client.java
java Client
```

The client connects to `127.0.0.1:9000`. To use another machine, change the IP in `program935.java`:

```java
Socket socket = new Socket("127.0.0.1", 9000);
```

## 💻 Commands

| Command | Description |
|---|---|
| `LIST` | List all files on the server |
| `EXISTS <FileName>` | Check whether a file exists |
| `INFO <FileName>` | Show name, size and permissions |
| `SIZE <FileName>` | Show file size in bytes |
| `GET <FileName>` | Download a file (saved as `Download_<FileName>`) |
| `PUT <FileName>` | Upload a file to the server |
| `RENAME <Old> <New>` | Rename a file on the server |
| `DELETE <FileName>` | Delete a file on the server |
| `HELP [COMMAND]` | Show the usage guide |
| `QUIT` | Disconnect and exit |

> Commands are not case sensitive. File names cannot contain spaces.

## 🧪 Example Session

```text
Enter command :
LIST
Files present on Server:
Notes.txt
Report.pdf

Enter command :
GET Notes.txt
File Size is : 2048
Download complete successfully

Enter command :
PUT Photo.jpg
READY
Upload completed successfully

Enter command :
HELP GET

Enter command :
QUIT
Thank you for using Marvellous FTP Server
Disconnected from server
```

## 🔧 How It Works

```text
 Client                                  Server
   |  --- TCP connect (port 9000) --->    |  accept() -> new thread per client
   |  <-- "Connected to ... Server" ---   |
   |  --- writeUTF("GET a.txt") ------>   |  parse command
   |  <-- writeUTF("File found") ------   |
   |  <-- writeLong(fileSize) ---------   |
   |  <-- raw bytes (1024 chunks) -----   |
   |  --- writeUTF("QUIT") ----------->   |  close socket, thread ends
```

- Commands and replies are text sent with `writeUTF` / `readUTF`
- File data is sent as the size (`writeLong`) followed by raw bytes

## 🔒 Security Notes

- The server hides its own source and class files from every command. The name is detected automatically from the running class, so renaming the class needs no code change.
- This is a learning project and not a hardened server.

## ⚠️ Known Limitations

- No login or encryption, so keep it on `127.0.0.1` or a trusted network
- File names like `../file.txt` are not rejected (no path restriction)
- `PUT` overwrites an existing server file without asking
- File names with spaces are not supported
- Very large `LIST` output may exceed the 64 KB limit of `writeUTF`
- One thread per client with no upper limit

## 🛣️ Future Improvements

- [ ] Login and password authentication
- [ ] Path-safety checks for all file names
- [ ] Dedicated shared folder for server files
- [ ] Thread pool instead of one thread per client
- [ ] Overwrite confirmation for `PUT`
- [ ] Support for file names with spaces

## 🧠 Concepts Demonstrated

TCP sockets · Client-server architecture · Multithreading · Binary file streaming · Custom command protocol · Input validation · Basic access control

## 👤 Author

**Your Name**
GitHub: [@yashkundalwal](https://github.com/yashkundalwal/FTP_Server)

---

<div align="center">⭐ If this project helped you, consider giving it a star!</div>

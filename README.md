Marvellous FTP Server & Client (Java)

A multi-threaded FTP-style file transfer system built from scratch with Java TCP sockets. One server handles many clients at the same time, and a command-line client lets you upload, download and manage files on the server.

Table of Contents
Features
Project Structure
Requirements
How to Run
Commands
Example Session
How It Works
Protocol Reference
Security Notes
Known Limitations
Concepts Demonstrated
Features
Multi-client server: every client connection runs in its own thread
Upload and download of any file type (binary safe, streamed in 1024-byte chunks)
File management: list, check existence, size, info, rename and delete
Built-in help: man-page style HELP and HELP <COMMAND> in the client
Input validation: wrong argument counts return a usage message instead of failing
Hidden server files: the server automatically hides its own .java and .class files from clients
Thread-safe client counter using AtomicInteger
Project Structure
Server.java    # Multi-threaded FTP server
Client.java    # Command-line FTP client
README.md
Requirements
Java JDK 8 or later (lambda expressions are used)
Two terminal windows
How to Run

Important: run the server and the client from different folders. The server reads and writes files in its own working directory, so running both in the same folder can overwrite the file being uploaded.

1. Start the server (terminal 1, server folder)

bash
javac Server.java
java Server

You should see:

--------------Marvellous Server Started--------------
Server is waiting for client request

2. Start the client (terminal 2, client folder)

bash
javac Client.java
java Client

The client connects to 127.0.0.1 on port 9000. To connect to another machine, change the IP address in program935.java:

java
Socket socket = new Socket("127.0.0.1", 9000);

Multiple clients can be started in separate terminals at the same time.

Commands
Command	Description
LIST	List all files on the server
EXISTS <FileName>	Check whether a file exists on the server
INFO <FileName>	Show file name, size, readable and writable status
SIZE <FileName>	Show file size in bytes
GET <FileName>	Download a file (saved locally as Download_<FileName>)
PUT <FileName>	Upload a file from your folder to the server
RENAME <OldFileName> <NewFileName>	Rename a file on the server
DELETE <FileName>	Delete a file on the server permanently
HELP [COMMAND]	Show the usage guide, or details for one command
QUIT	Disconnect and exit the client

Notes:

Commands are not case sensitive (get is the same as GET).
File names cannot contain spaces.
HELP runs on the client and sends nothing to the server.
Example Session
Enter command :
LIST
Files present on Server:
Notes.txt
Report.pdf

Enter command :
SIZE Notes.txt
File size is : 2048 bytes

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
NAME
    GET - download a file from the server
SYNOPSIS
    GET <FileName>
...

Enter command :
QUIT
Thank you for using Marvellous FTP Server
Disconnected from server
How It Works
 Client                                   Server
   |  ---- TCP connect (port 9000) ---->    |  accept() -> new Thread per client
   |  <---- "Connected to ... Server" ---   |
   |                                        |
   |  ---- writeUTF("GET a.txt") ------->   |  parse command
   |  <---- writeUTF("File found") ------   |
   |  <---- writeLong(fileSize) ---------   |
   |  <---- raw bytes (1024 chunks) -----   |
   |                                        |
   |  ---- writeUTF("QUIT") ------------>   |  close socket, thread ends
The server runs an infinite accept() loop. Each accepted socket is handed to HandleClientRequest in a new thread.
Each thread reads commands in a loop until the client sends QUIT.
Communication uses DataInputStream and DataOutputStream.
Protocol Reference

All commands are plain text sent with writeUTF, and every command gets one text reply with readUTF, except the two transfer commands below.

GET (download)

Client sends GET <name>
Server replies File found or FILE_NOT_FOUND
If found, server sends the size with writeLong, then the raw bytes
Client reads exactly size bytes and saves them as Download_<name>

PUT (upload)

Client checks the file exists locally, then sends PUT <name>
Server replies READY
Client sends the size with writeLong, then the raw bytes
Server reads exactly size bytes, saves the file, and replies with a final status message

Other commands (LIST, EXISTS, INFO, SIZE, RENAME, DELETE, QUIT) send one command and receive one text reply.

Security Notes
Hidden files: the server hides its own source and compiled class files from every command (LIST, GET, PUT, INFO, SIZE, EXISTS, RENAME, DELETE). The name is detected automatically from the running class, so renaming the class needs no code change.
This is a learning project, not a hardened server. See the limitations below.
Known Limitations
No login or encryption. Anyone who can reach port 9000 can use the server. Keep it on 127.0.0.1 or a trusted network.
No path restriction. File names such as ../file.txt are not rejected, so clients may reach files outside the server folder. Rejecting names that contain /, \ or .. is the recommended next improvement.
PUT overwrites an existing server file with the same name without asking.
File names with spaces are not supported because commands are split on spaces.
Very large LIST output may exceed the 64 KB limit of writeUTF (fine for normal folders).
One thread per client with no upper limit.
Concepts Demonstrated
TCP socket programming (ServerSocket, Socket)
Client-server architecture
Multithreading and thread-safe counters (AtomicInteger)
Binary file streaming with fixed-size buffers
Designing a simple text command protocol
Input validation and error handling
Basic access control by hiding server files
Future Improvements
Login and password authentication
Path-safety checks for all file names
Dedicated shared folder for server files
Thread pool instead of one thread per client
Overwrite confirmation for PUT
Support for file names with spaces
License

Free to use for learning and educational purposes.

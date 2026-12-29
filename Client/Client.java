import java.io.*;
import java.net.*;
import java.util.*;

class Client
{
    public static void main(String A[])
    {
        Scanner sobj = new Scanner(System.in);
        try
        {
            System.out.println("-----------------------------------------------------");
            System.out.println("--------------Marvellous Client Started--------------");
            System.out.println("-----------------------------------------------------");

            Socket socket = new Socket("127.0.0.1", 9000);

            System.out.println("Connection with server is successful");

            DataInputStream dis = new DataInputStream(socket.getInputStream());

            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            System.out.println(dis.readUTF());

            while(true)
            {
                System.out.println("-----------------------------------------------------");
                System.out.println("FTP Commands");
                System.out.println("-----------------------------------------------------");

                System.out.println("LIST");
                System.out.println("EXISTS <FileName>");
                System.out.println("INFO <FileName>");
                System.out.println("SIZE <FileName>");
                System.out.println("GET <FileName>");
                System.out.println("PUT <FileName>");
                System.out.println("DELETE <FileName>");
                System.out.println("RENAME <OldFileName> <NewFileName>");
                System.out.println("HELP <COMMAND>");
                System.out.println("QUIT");

                System.out.println("-----------------------------------------------------");

                System.out.println("Enter command : ");
                String command = sobj.nextLine();

                // Server (HandleClientRequest) and Client (main)
                String parts[] = command.trim().split("\\s+");

                String operation = parts[0].toUpperCase();

                if(operation.equals("GET"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : GET <FileName>");
                        continue;
                    }
                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    if(response.equals("FILE_NOT_FOUND"))
                    {
                        System.out.println("File not found on Server");
                        continue;
                    }

                    long filesize = dis.readLong();

                    System.out.println("File Size is : " + filesize);

                    String newfilename = "Download_"+parts[1];

                    FileOutputStream fos = new FileOutputStream(newfilename);

                    byte Buffer[] = new byte[1024];

                    long recieved = 0;

                    while(recieved < filesize)
                    {
                        long remaining = filesize - recieved;

                        int toread = 0;

                        if(remaining > Buffer.length)
                        {
                            toread = Buffer.length;
                        }
                        else
                        {
                            toread = (int)remaining;
                        }

                        int bytesread = dis.read(Buffer,0,toread);

                        if(bytesread == -1)
                        {
                            break;
                        }

                        fos.write(Buffer,0,bytesread);

                        recieved = recieved + bytesread;
                    } // End of while

                    fos.close();

                    if(recieved == filesize)
                    {
                        System.out.println("Download complete successfully");
                    }
                    else
                    {
                        System.out.println("Download failed");
                    }
                }
                else if(operation.equals("PUT"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : PUT <FileName>");
                        continue;
                    }

                    File file = new File(parts[1]);

                    if(file.exists() == false || file.isFile() == false)
                    {
                        System.out.println("File not exist");
                        continue;
                    }

                    dos.writeUTF(command);

                    String response = dis.readUTF();

                    System.out.println(response);

                    if(response.equals("READY") == true)
                    {
                        long filesize = file.length();

                        dos.writeLong(filesize);

                        FileInputStream fis = new FileInputStream(file);

                        byte Buffer[] = new byte[1024];

                        int bytesread = 0;

                        while((bytesread = fis.read(Buffer)) != -1)
                        {
                            dos.write(Buffer,0,bytesread);
                        }

                        dos.flush();
                        fis.close();

                        System.out.println(dis.readUTF());
                    }

                }
                else if(operation.equals("INFO"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : INFO <FileName>");
                        continue;
                    }
                    dos.writeUTF(command);

                    System.out.println("-----------------------------------------------------");

                    String response = dis.readUTF();

                    System.out.println("File Information is: ");
                    System.out.println(response);

                    System.out.println("-----------------------------------------------------");
                }
                else if(operation.equals("SIZE"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : SIZE <FileName>");
                        continue;
                    }
                    dos.writeUTF(command);

                    System.out.println("-----------------------------------------------------");

                    String response = dis.readUTF();

                    System.out.println(response);

                    System.out.println("-----------------------------------------------------");
                }
                else if(operation.equals("EXISTS"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : EXISTS <FileName>");
                        continue;
                    }
                    dos.writeUTF(command);

                    System.out.println("-----------------------------------------------------");

                    String response = dis.readUTF();

                    System.out.println(response);

                    System.out.println("-----------------------------------------------------");
                }
                else if(operation.equals("RENAME"))
                {
                    if(parts.length != 3)
                    {
                        System.out.println("Usage : RENAME <OldFileName> <NewFileName>");
                        continue;
                    }
                    dos.writeUTF(command);

                    System.out.println("-----------------------------------------------------");

                    String response = dis.readUTF();

                    System.out.println(response);

                    System.out.println("-----------------------------------------------------");
                }
                else if(operation.equals("DELETE"))
                {
                    if(parts.length != 2)
                    {
                        System.out.println("Usage : DELETE <FileName>");
                        continue;
                    }
                    dos.writeUTF(command);

                    System.out.println("-----------------------------------------------------");

                    String response = dis.readUTF();

                    System.out.println(response);

                    System.out.println("-----------------------------------------------------");
                }
                else if(operation.equals("LIST"))
                {
                    if(parts.length != 1)
                    {
                        System.out.println("Usage : LIST");
                        continue;
                    }
                    dos.writeUTF(command);

                    System.out.println("-----------------------------------------------------");

                    String response = dis.readUTF();

                    System.out.println("Files present on Server: ");
                    System.out.println(response);

                    System.out.println("-----------------------------------------------------");
                }
                else if(operation.equals("HELP"))
                {
                    if(parts.length > 2)
                    {
                        System.out.println("Usage : HELP [COMMAND]");
                        continue;
                    }

                    if(parts.length == 1)
                    {
                        ShowHelp("");
                    }
                    else
                    {
                        ShowHelp(parts[1].toUpperCase());
                    }
                }
                else if(operation.equals("QUIT"))
                {
                    if(parts.length != 1)
                    {
                        System.out.println("Usage : QUIT");
                        continue;
                    }

                    System.out.println("Thank you for using Marvellous FTP Server");
                    dos.writeUTF(command);
                    
                    String response = dis.readUTF();
                    System.out.println(response);
                    break;  // It will terminate the client loop
                }
                else
                {
                    System.out.println("There is no such command");
                    continue;
                }
            } // End of while

            dos.close();
            dis.close();
            socket.close();
            sobj.close();
        } // End of try
        catch(Exception eobj)
        {
            System.out.println("Exception Occurred: "+eobj);
        }
    } // End of Main 

    public static void ShowHelp(String topic)
    {
        System.out.println("-----------------------------------------------------");

        if(topic.equals(""))
        {
            System.out.println("NAME");
            System.out.println("    Marvellous FTP Client - transfer and manage files on the server");
            System.out.println();
            System.out.println("COMMANDS");
            System.out.println("    LIST                              List all files on the server");
            System.out.println("    EXISTS <FileName>                 Check whether a file exists");
            System.out.println("    INFO <FileName>                   Show name, size and permissions");
            System.out.println("    SIZE <FileName>                   Show file size in bytes");
            System.out.println("    GET <FileName>                    Download a file from the server");
            System.out.println("    PUT <FileName>                    Upload a file to the server");
            System.out.println("    DELETE <FileName>                 Delete a file on the server");
            System.out.println("    RENAME <OldFileName> <NewFileName>  Rename a file on the server");
            System.out.println("    HELP [COMMAND]                    Show this guide or help for one command");
            System.out.println("    QUIT                              Disconnect from the server");
            System.out.println();
            System.out.println("NOTES");
            System.out.println("    Commands are not case sensitive (get = GET).");
            System.out.println("    File names cannot contain spaces.");
            System.out.println("    Type HELP <COMMAND> for details, e.g. HELP GET");
        }
        else if(topic.equals("LIST"))
        {
            System.out.println("NAME\n    LIST - list files on the server\n");
            System.out.println("SYNOPSIS\n    LIST\n");
            System.out.println("DESCRIPTION\n    Shows every file in the server's working directory.");
            System.out.println("    Folders are not shown.");
        }
        else if(topic.equals("EXISTS"))
        {
            System.out.println("NAME\n    EXISTS - check if a file exists on the server\n");
            System.out.println("SYNOPSIS\n    EXISTS <FileName>\n");
            System.out.println("EXAMPLE\n    EXISTS Demo.txt");
        }
        else if(topic.equals("INFO"))
        {
            System.out.println("NAME\n    INFO - show details of a server file\n");
            System.out.println("SYNOPSIS\n    INFO <FileName>\n");
            System.out.println("DESCRIPTION\n    Displays the file name, size in bytes, and whether");
            System.out.println("    it is readable and writable.\n");
            System.out.println("EXAMPLE\n    INFO Demo.txt");
        }
        else if(topic.equals("SIZE"))
        {
            System.out.println("NAME\n    SIZE - show the size of a server file\n");
            System.out.println("SYNOPSIS\n    SIZE <FileName>\n");
            System.out.println("EXAMPLE\n    SIZE Demo.txt");
        }
        else if(topic.equals("GET"))
        {
            System.out.println("NAME\n    GET - download a file from the server\n");
            System.out.println("SYNOPSIS\n    GET <FileName>\n");
            System.out.println("DESCRIPTION\n    Copies the file from the server to your current folder.");
            System.out.println("    The downloaded file is saved as Download_<FileName>.\n");
            System.out.println("EXAMPLE\n    GET Demo.txt   (saved as Download_Demo.txt)");
        }
        else if(topic.equals("PUT"))
        {
            System.out.println("NAME\n    PUT - upload a file to the server\n");
            System.out.println("SYNOPSIS\n    PUT <FileName>\n");
            System.out.println("DESCRIPTION\n    Sends a file from your current folder to the server.");
            System.out.println("    The file must exist locally. An existing server file");
            System.out.println("    with the same name is overwritten.\n");
            System.out.println("EXAMPLE\n    PUT Notes.txt");
        }
        else if(topic.equals("DELETE"))
        {
            System.out.println("NAME\n    DELETE - remove a file from the server\n");
            System.out.println("SYNOPSIS\n    DELETE <FileName>\n");
            System.out.println("WARNING\n    The file is deleted permanently.\n");
            System.out.println("EXAMPLE\n    DELETE Old.txt");
        }
        else if(topic.equals("RENAME"))
        {
            System.out.println("NAME\n    RENAME - rename a file on the server\n");
            System.out.println("SYNOPSIS\n    RENAME <OldFileName> <NewFileName>\n");
            System.out.println("DESCRIPTION\n    The source file must exist and the new name must");
            System.out.println("    be different from the old one.\n");
            System.out.println("EXAMPLE\n    RENAME Demo.txt DemoX.txt");
        }
        else if(topic.equals("HELP"))
        {
            System.out.println("NAME\n    HELP - show usage guide\n");
            System.out.println("SYNOPSIS\n    HELP\n    HELP <COMMAND>\n");
            System.out.println("EXAMPLE\n    HELP PUT");
        }
        else if(topic.equals("QUIT"))
        {
            System.out.println("NAME\n    QUIT - disconnect from the server\n");
            System.out.println("SYNOPSIS\n    QUIT\n");
            System.out.println("DESCRIPTION\n    Closes the connection and exits the client.");
        }
        else
        {
            System.out.println("No help available for: " + topic);
            System.out.println("Type HELP to see all commands.");
        }

        System.out.println("-----------------------------------------------------");
    }
} // End of Class
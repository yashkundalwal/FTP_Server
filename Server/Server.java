import java.io.*;
import java.net.*;

class Server
{
    public static void main(String A[])
    {
        try
        {
            ServerSocket serversocket = new ServerSocket(9000);
            System.out.println("-----------------------------------------------------");
            System.out.println("--------------Marvellous Server Started--------------");
            System.out.println("-----------------------------------------------------");

            // Loop for multiple client request 
            while(true)
            {
                System.out.println("Server is waiting for client request");

                Socket clientsocket = serversocket.accept();

                System.out.println("Client connected successfully");

                // Thread gets created for client
                Thread t = new Thread(() -> HandleClientRequest(clientsocket));

                t.start();
            } // End of while
        } // End of try

        catch(Exception eobj)
        {
            System.out.println("Exception Occurred: "+eobj);
        }
    } // End of Main

    public static java.util.concurrent.atomic.AtomicInteger ClientCount =
        new java.util.concurrent.atomic.AtomicInteger(1);

    // Request Handler for each client request
    public static void HandleClientRequest(Socket socket)
    {
        System.out.println("New Thread gets created for client" + ClientCount.getAndIncrement());
        try
        {
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            dos.writeUTF("Connected to Marvellous Server");

            while(true)
            {
                // Read command from client
                String command = dis.readUTF();

                System.out.println("Command recieved from client: "+ command);

                // Server (HandleClientRequest) and Client (main)
                String parts[] = command.trim().split("\\s+");

                String operation = parts[0].toUpperCase();

                if(operation.equals("QUIT"))
                {
                    if(parts.length != 1)
                    {
                        dos.writeUTF("Usage : QUIT");
                        continue;
                    }

                    dos.writeUTF("Disconnected from server");

                    ClientCount.decrementAndGet();

                    break;
                }

                // GET A.txt (Download)
                if(operation.equals("GET"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Usage : GET <FileName>");
                        continue;
                    }

                    String filename = parts[1];

                    File file = new File(filename);

                    if(file.exists() == false || file.isFile() == false || IsHidden(filename))
                    {
                        dos.writeUTF("FILE_NOT_FOUND");
                        continue;
                    }

                    dos.writeUTF("File found");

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

                    System.out.println("File send successfully");
                }

                // PUT B.txt (Upload)
                else if(operation.equals("PUT"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Usage : PUT <FileName>");
                        continue;
                    }

                    String filename = parts[1];

                    if(IsHidden(filename))
                    {
                        dos.writeUTF("Invalid file name");
                        continue;
                    }

                    dos.writeUTF("READY");

                    long filesize = dis.readLong();

                    FileOutputStream fos = new FileOutputStream(filename);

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
                        System.out.println("Upload complete successfully");
                        dos.writeUTF("Upload completed successfully");
                    }
                    else
                    {
                        System.out.println("Upload failed");
                        dos.writeUTF("Upload failed");
                    }
                }

                // INFO Demo.txt
                else if(operation.equals("INFO"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Usage : INFO <FileName>");
                        continue;
                    }

                    if(IsHidden(parts[1]))
                    {
                        dos.writeUTF("File does not exist");
                        continue;
                    }

                    File file = new File(parts[1]);

                    if(file.exists() && file.isFile())
                    {
                        String info = "";

                        info = info + "File name: " + file.getName() + "\n";
                        info = info + "File size: " + file.length() + " bytes \n";
                        info = info + "Readable: " + file.canRead() + "\n";
                        info = info + "Writable: " + file.canWrite() + "\n";

                        dos.writeUTF(info);
                    }
                    else
                    {
                        dos.writeUTF("File does not exist");
                    }
                }

                // SIZE Demo.txt
                else if(operation.equals("SIZE"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Usage : SIZE <FileName>");
                        continue;
                    }

                    if(IsHidden(parts[1]))
                    {
                        dos.writeUTF("File does not exist");
                        continue;
                    }

                    File file = new File(parts[1]);

                    if(file.exists() && file.isFile())
                    {
                        dos.writeUTF("File size is : " + file.length() + " bytes");
                    }
                    else
                    {
                        dos.writeUTF("File does not exist");
                    }
                }

                // EXISTS Demo.txt
                else if(operation.equals("EXISTS"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Usage : EXISTS <FileName>");
                        continue;
                    }

                    if(IsHidden(parts[1]))
                    {
                        dos.writeUTF("File does not exist");
                        continue;
                    }

                    File file = new File(parts[1]);

                    if(file.exists())
                    {
                        dos.writeUTF("File Exits");
                    }
                    else
                    {
                        dos.writeUTF("File does not exist");
                    }
                }

                // RENAME Demo.txt DemoX.txt
                else if(operation.equals("RENAME"))
                {
                    if(parts.length != 3)
                    {
                        dos.writeUTF("Usage : RENAME <OldFileName> <NewFileName>");
                        continue;
                    }

                    if(IsHidden(parts[1]) || IsHidden(parts[2]))
                    {
                        dos.writeUTF("Source file does not exist");
                        continue;
                    }

                    File oldfile = new File(parts[1]);

                    File newfile = new File(parts[2]);

                    if(oldfile.exists() == false)
                    {
                        dos.writeUTF("Source file does not exist");
                        continue;
                    }

                    if((oldfile.getName()).equals((newfile.getName())))
                    {
                        dos.writeUTF("New File name is same as previous");
                        continue;
                    }

                    if(oldfile.renameTo(newfile))
                    {
                        dos.writeUTF("File renamed successfully");
                    }
                    else
                    {
                        dos.writeUTF("Unable to rename file");
                    }
                }

                // DELETE Demo.txt
                else if(operation.equals("DELETE"))
                {
                    if(parts.length != 2)
                    {
                        dos.writeUTF("Usage : DELETE <FileName>");
                        continue;
                    }

                    if(IsHidden(parts[1]))
                    {
                        dos.writeUTF("File does not exist");
                        continue;
                    }

                    File file = new File(parts[1]);

                    if(file.exists() == false)
                    {
                        dos.writeUTF("There is no such file");
                        continue;
                    }

                    if(file.delete())
                    {
                        dos.writeUTF("File deleted successfully");
                    }
                    else
                    {
                        dos.writeUTF("Unable to delete the file");
                    }
                }

                // LIST
                else if(operation.equals("LIST"))
                {
                    if(parts.length != 1)
                    {
                        dos.writeUTF("Usage : LIST");
                        continue;
                    }

                    File folder = new File("."); // Current Directory cha object

                    File files[] = folder.listFiles();

                    String result = "";

                    if(files != null)
                    {
                        for(File f : files)
                        {
                            if(f.isFile() && IsHidden(f.getName()) == false)
                            {
                                result = result + f.getName() + "\n";
                            }
                        }
                    }

                    if(result.length() == 0)
                    {
                        result = "No files available";
                    }

                    dos.writeUTF(result);

                }
                else
                {
                    dos.writeUTF("Invalid Operation");
                }
            } // End of while
        } // End of try

        catch(Exception eobj)
        {
            System.out.println("Exception occured : "+eobj);
        }

        finally
        {
            try
            {
                socket.close();
            }
            catch(Exception e)
            {
            }
            System.out.println("Client Disconnected");
        }
    } // End of Handle Client Request Method

    // Name of the class this code is running in, fetched automatically
    public static final String SelfName =
            java.lang.invoke.MethodHandles.lookup().lookupClass().getSimpleName();

    // Files that clients must never see or touch (the server's own code files)
    public static boolean IsHidden(String name)
    {
        return name.equalsIgnoreCase(SelfName + ".java") || name.equalsIgnoreCase(SelfName + ".class");
    }

} // End of class
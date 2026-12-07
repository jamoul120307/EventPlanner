// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com

// @author Dr. Robert Lagani&egrave;re
// @author Dr. Timothy C. Lethbridge
// @author Fran&ccedil;ois  B&eacutel;langer
// @author Paul Holden
// @version February 2001 (2.12)

package ocsf.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;

public abstract class AbstractClient implements Runnable
{

// INSTANCE VARIABLES ***********************************************

  private Socket clientSocket;

  private ObjectOutputStream output;

  private ObjectInputStream input;

  private Thread clientReader;

  private boolean readyToStop= false;

  private String host;

  private int port;

// CONSTRUCTORS *****************************************************

  public AbstractClient(String host, int port)
  {
    // Initialize variables
    this.host = host;
    this.port = port;
  }

// INSTANCE METHODS *************************************************

  final public void openConnection() throws IOException
  {
    // Do not do anything if the connection is already open
    if(isConnected())
      return;

    //Create the sockets and the data streams
    try
    {
      clientSocket= new Socket(host, port);
      output = new ObjectOutputStream(clientSocket.getOutputStream());
      input = new ObjectInputStream(clientSocket.getInputStream());
    }
    catch (IOException ex)
    // All three of the above must be closed when there is a failure
    // to create any of them
    {
      try
      {
        closeAll();
      }
      catch (Exception exc) { }

      throw ex; // Rethrow the exception.
    }

    clientReader = new Thread(this);  //Create the data reader thread
    readyToStop = false;
    clientReader.start();  //Start the thread
  }

  final public void sendToServer(Object msg) throws IOException
  {
    if (clientSocket == null || output == null)
      throw new SocketException("socket does not exist");

    output.writeObject(msg);
    output.reset();
  }

  final public void closeConnection() throws IOException
  {
    // Prevent the thread from looping any more
    readyToStop= true;

    try
    {
      closeAll();
    }
    finally
    {
      // Call the hook method
      connectionClosed();
    }
  }

// ACCESSING METHODS ------------------------------------------------

  // return true if the client is connnected
  final public boolean isConnected()
  {
    return clientReader!=null && clientReader.isAlive();
  }

  // return the port number.
  final public int getPort()
  {
    return port;
  }

  final public void setPort(int port)
  {
    this.port = port;
  }

  // return the host name.
  final public String getHost()
  {
    return host;
  }

  final public void setHost(String host)
  {
    this.host = host;
  }

  // returns the client's description.
  // return the client's Inet address.
  final public InetAddress getInetAddress()
  {
    return clientSocket.getInetAddress();
  }

// RUN METHOD -------------------------------------------------------

  final public void run()
  {
    connectionEstablished();

    // The message from the server
    Object msg;

    // Loop waiting for data

    try
    {
      while(!readyToStop)
      {
        // Get data from Server and send it to the handler
        // The thread waits indefinitely at the following
        // statement until something is received from the server
        msg = input.readObject();

        // Concrete subclasses do what they want with the
        // msg by implementing the following method
        handleMessageFromServer(msg);
      }
    }
    catch (Exception exception)
    {
      if(!readyToStop)
      {
        try
        {
          closeAll();
        }
        catch (Exception ex) { }

        connectionException(exception);
      }
    }
    finally
    {
      clientReader = null;
    }
  }

// METHODS DESIGNED TO BE OVERRIDDEN BY CONCRETE SUBCLASSES ---------

  protected void connectionClosed() {}

  protected void connectionException(Exception exception) {}

  protected void connectionEstablished() {}

  protected abstract void handleMessageFromServer(Object msg);

// METHODS TO BE USED FROM WITHIN THE FRAMEWORK ONLY ----------------

  private void closeAll() throws IOException
  {
    try
    {
      //Close the socket
      if (clientSocket != null)
        clientSocket.close();

      //Close the output stream
      if (output != null)
        output.close();

      //Close the input stream
      if (input != null)
        input.close();
    }
    finally
    {
      // Set the streams and the sockets to NULL no matter what
      // Doing so allows, but does not require, any finalizers
      // of these objects to reclaim system resources if and
      // when they are garbage collected.
      output = null;
      input = null;
      clientSocket = null;
    }
  }
}
// end of AbstractClient class

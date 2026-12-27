# WishTogether – Client

## Overview

The WishTogether Client is a JavaFX desktop application that allows users to manage wishlists, connect with friends, contribute toward gifts, and communicate through private chats.

The Client communicates with the WishTogether Server using Java Sockets and object serialization.

## Features

- User registration and login.
- Browse available products.
- Add and remove products from personal wishlists.
- Search for users and manage friend requests.
- View friends' wishlists.
- Contribute money toward friends' gifts.
- Track gift contribution progress.
- Private conversations with friends.
- Secret gift-coordination chats.
- Notifications for friend activities and gift contributions.
- User profiles and contribution history.

## Technologies Used

- Java
- JavaFX
- FXML
- Maven
- Java Sockets
- Object Serialization

## Requirements

Before running the Client, make sure you have:

- A compatible JDK installed.
- Apache Maven or NetBeans IDE.
- The WishTogether Server running.
- Access to the server's IP address and port.

## How to Run

### 1. Open the Project

Open the Client Maven project in NetBeans.

Wait for Maven to download and resolve all required dependencies.

### 2. Configure the Server Connection

The Client must connect to the computer hosting the WishTogether Server.

Configure the connection using:

- **Host:** Server IP address.
- **Port:** 5005.

If the Client and Server are running on the same computer, use:

`localhost`

If they are running on different computers on the same network, use the server computer's local IP address.

### 3. Start the Client

Run the project through NetBeans.

Alternatively, open a terminal inside the directory containing `pom.xml` and execute:

```bash
mvn javafx:run
```

### 4. Start Using the Application

Once the application opens:

1. Register a new account or sign in.
2. Browse the available products.
3. Create and manage your wishlist.
4. Add friends.
5. Explore friends' wishlists.
6. Contribute toward gifts.
7. Communicate through private chats.
8. Check notifications and your profile.

## Important Notes

- The Server must be running before connecting.
- The Client must use the correct server IP address and port.
- When connecting from another computer, both devices should be able to communicate over the network.
- The server computer's firewall must allow TCP connections on port 5005.

## Team Members

- Yousef Waleed
- Betty Bassem
- Shahd Mohamed
- George Sameh

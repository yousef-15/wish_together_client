package Interface;

import sharedClasses.ChatMessages;

public interface MessageListener {

    void onMessageReceived(ChatMessages message);
}

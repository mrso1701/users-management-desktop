package com.jcaa.usersmanagement.application.port.out;

import java.nio.file.Path;

import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;

public interface EmailSenderPort {
  void send(EmailDestinationModel destination);

  default void sendWithAttachment(
      final EmailDestinationModel destination, final Path attachmentPath) {
    send(destination);
  }
}

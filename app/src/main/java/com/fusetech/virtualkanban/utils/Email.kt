package com.fusetech.virtualkanban.utils

import java.util.*
import javax.mail.*
import javax.mail.internet.*

class Email {
    fun sendEmail(emailFrom: String, emailTo: String, subject: String, text: String) {
        val currentThread = Thread.currentThread()
        val oldClassLoader = currentThread.contextClassLoader
        try {
            currentThread.contextClassLoader = Email::class.java.classLoader
            val props = Properties()
            props["mail.smtp.host"] = "smtp.mersen.fr"
            props["mail.smtp.port"] = "25"
            val session = Session.getInstance(props)

            val mimeMessage = MimeMessage(session)
            mimeMessage.setFrom(InternetAddress(emailFrom))
            mimeMessage.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(emailTo, false)
            )
            mimeMessage.setText(text)
            mimeMessage.subject = subject
            mimeMessage.sentDate = Date()

            val smtpTransport = session.getTransport("smtp")
            smtpTransport.connect()
            smtpTransport.sendMessage(mimeMessage, mimeMessage.allRecipients)
            smtpTransport.close()
        } catch (messagingException: MessagingException) {
            messagingException.printStackTrace()
        } finally {
            currentThread.contextClassLoader = oldClassLoader
        }
    }
}

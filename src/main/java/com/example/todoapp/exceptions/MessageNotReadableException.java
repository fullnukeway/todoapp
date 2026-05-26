package com.example.todoapp.exceptions;

public class MessageNotReadableException extends RuntimeException
{
    public MessageNotReadableException()
    {
        super("Invalid Data. Please try again.");
    }
}

package org.example;

import org.example.service.AccountService;

public class Main {
    public static void main(String[] args) {
        AccountService service = new AccountService(4, 2, 30);
        service.run();
    }
}
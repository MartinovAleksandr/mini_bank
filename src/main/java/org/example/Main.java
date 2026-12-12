package org.example;

import bank.adapters.*;
import bank.application.*;
import bank.domain.*;
import bank.ports.*;


import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== РќРђРЎРўР РћР™РљРђ Р‘РђРќРљРђ ===");
        System.out.println("Р’С‹Р±РµСЂРёС‚Рµ РїРѕР»РёС‚РёРєСѓ РєРѕРјРёСЃСЃРёРё Р·Р° РїРµСЂРµРІРѕРґ:");
        System.out.println("1 - Р‘РµР· РєРѕРјРёСЃСЃРёРё");
        System.out.println("2 - РџСЂРѕС†РµРЅС‚РЅР°СЏ РєРѕРјРёСЃСЃРёСЏ");
        int commType = readInt(scanner);

        CommissionPolicy policy;
        if (commType == 2) {
            System.out.print("Р’РІРµРґРёС‚Рµ РїСЂРѕС†РµРЅС‚ РєРѕРјРёСЃСЃРёРё (РЅР°РїСЂРёРјРµСЂ, 1 РґР»СЏ 1%): ");
            double percent = readDouble(scanner);
            policy = new PercentCommission(percent);
        } else {
            policy = new NoCommission();
        }
        TransferService transferService = new TransferService(policy, new ConsoleNotificationService());

        System.out.println("\n=== РЎРћР—Р”РђРќРР• РЎР§РЃРўРђ ===");
        AccountNumber number = readAccountNumber(scanner, "Р’РІРµРґРёС‚Рµ РЅРѕРјРµСЂ СЃС‡С‘С‚Р°: ");

        System.out.print("Р’РІРµРґРёС‚Рµ РІР»Р°РґРµР»СЊС†Р°: ");
        String owner = scanner.nextLine();

        System.out.print("РќР°С‡Р°Р»СЊРЅС‹Р№ Р±Р°Р»Р°РЅСЃ: ");
        double balance = readDouble(scanner);

        System.out.println("Р’С‹Р±РµСЂРёС‚Рµ С‚РёРї СЃС‡С‘С‚Р°:");
        System.out.println("1 - Р”РµР±РµС‚РѕРІС‹Р№ (DebitAccount)");
        System.out.println("2 - РЎР±РµСЂРµРіР°С‚РµР»СЊРЅС‹Р№ (SavingsAccount)");
        System.out.println("3 - РљСЂРµРґРёС‚РЅС‹Р№ (CreditAccount)");
        int type = readInt(scanner);

        BankAccount account;
        if (type == 2) {
            System.out.print("Р’РІРµРґРёС‚Рµ РјРёРЅРёРјР°Р»СЊРЅС‹Р№ РѕСЃС‚Р°С‚РѕРє: ");
            double minBalance = readDouble(scanner);
            account = new SavingsAccount(number, owner, balance, minBalance);
        } else if (type == 3) {
            System.out.print("Р’РІРµРґРёС‚Рµ РєСЂРµРґРёС‚РЅС‹Р№ Р»РёРјРёС‚: ");
            double creditLimit = readDouble(scanner);
            account = new CreditAccount(number, owner, balance, creditLimit);
        } else {
            account = new DebitAccount(number, owner, balance);
        }

        System.out.println("\nРЎС‡С‘С‚ СЃРѕР·РґР°РЅ: " + account.getOwner()
                + " | Р‘Р°Р»Р°РЅСЃ: " + account.getBalance());

        while (true) {
            System.out.println("\n--- РњР•РќР® ---");
            System.out.println("1. РџРѕРїРѕР»РЅРёС‚СЊ (deposit)");
            System.out.println("2. РЎРЅСЏС‚СЊ (withdraw)");
            System.out.println("3. РџРѕРєР°Р·Р°С‚СЊ Р±Р°Р»Р°РЅСЃ");
            System.out.println("4. РЎРґРµР»Р°С‚СЊ РїРµСЂРµРІРѕРґ (transfer)");
            System.out.println("0. Р’С‹С…РѕРґ");
            System.out.print("Р’С‹Р±РѕСЂ: ");

            int choice = readInt(scanner);

            if (choice == 1){
                System.out.print("РЎСѓРјРјР° РґР»СЏ РїРѕРїРѕР»РЅРµРЅРёСЏ: ");
                double dep = readDouble(scanner);
                try {
                    account.deposit(dep);
                    System.out.println("Р‘Р°Р»Р°РЅСЃ РїРѕСЃР»Рµ РїРѕРїРѕР»РЅРµРЅРёСЏ: " + account.getBalance());
                } catch (IllegalArgumentException e) {
                    System.out.println("РћС€РёР±РєР°: " + e.getMessage());
                }
            }
            else if (choice == 2){
                System.out.print("РЎСѓРјРјР° РґР»СЏ СЃРЅСЏС‚РёСЏ: ");
                double wd = readDouble(scanner);
                try {
                    account.withdraw(wd);
                    System.out.println("РЈСЃРїРµС€РЅРѕ. РќРѕРІС‹Р№ Р±Р°Р»Р°РЅСЃ: " + account.getBalance());
                } catch (IllegalArgumentException | InsufficientFundsException e) {
                    System.out.println("РћС‚РєР°Р·Р°РЅРѕ: " + e.getMessage()
                            + ". Р‘Р°Р»Р°РЅСЃ РЅРµ РёР·РјРµРЅРёР»СЃСЏ: " + account.getBalance());
                }
            }
            else if (choice == 3){
                System.out.println("РўРµРєСѓС‰РёР№ Р±Р°Р»Р°РЅСЃ: " + account.getBalance());
            }
            else if (choice == 4){
                System.out.println("--- РЎРѕР·РґР°РЅРёРµ СЃС‡С‘С‚Р° РїРѕР»СѓС‡Р°С‚РµР»СЏ ---");
                AccountNumber toNumber = readAccountNumber(scanner, "Р’РІРµРґРёС‚Рµ РЅРѕРјРµСЂ СЃС‡С‘С‚Р° РїРѕР»СѓС‡Р°С‚РµР»СЏ: ");
                if (toNumber.equals(account.getNumber())) {
                    System.out.println("РћС€РёР±РєР°: РЅРµР»СЊР·СЏ РїРµСЂРµРІРµСЃС‚Рё РЅР° С‚РѕС‚ Р¶Рµ СЃР°РјС‹Р№ СЃС‡С‘С‚.");
                    continue;
                }

                System.out.print("Р’РІРµРґРёС‚Рµ РёРјСЏ РїРѕР»СѓС‡Р°С‚РµР»СЏ: ");
                String toOwner = scanner.nextLine();
                BankAccount toAccount = new DebitAccount(toNumber, toOwner, 0);

                System.out.print("РЎСѓРјРјР° РїРµСЂРµРІРѕРґР°: ");
                double amount = readDouble(scanner);

                try {
                    double balanceBeforeTransfer = account.getBalance();
                    transferService.transfer(account, toAccount, amount);
                    System.out.println("РџРµСЂРµРІРѕРґ СѓСЃРїРµС€РЅРѕ РІС‹РїРѕР»РЅРµРЅ!");
                    System.out.println("РЎРїРёСЃР°РЅРѕ СЃРѕ СЃС‡С‘С‚Р° (СЃ СѓС‡С‘С‚РѕРј РєРѕРјРёСЃСЃРёРё): " + (balanceBeforeTransfer - account.getBalance()));
                    System.out.println("Р’Р°С€ РЅРѕРІС‹Р№ Р±Р°Р»Р°РЅСЃ: " + account.getBalance());
                    System.out.println("Р‘Р°Р»Р°РЅСЃ РїРѕР»СѓС‡Р°С‚РµР»СЏ (" + toOwner + "): " + toAccount.getBalance());
                } catch (IllegalArgumentException | InsufficientFundsException
                         | TransferLimitExceededException e) {
                    System.out.println("РџРµСЂРµРІРѕРґ РЅРµ СѓРґР°Р»СЃСЏ: " + e.getMessage());
                }
            }
            else if (choice == 0){
                System.out.println("Р’С‹С…РѕРґ...");
                return;
            }
            else{
                System.out.println("РќРµС‚ С‚Р°РєРѕРіРѕ РїСѓРЅРєС‚Р°.");
            }
        }
    }

    private static AccountNumber readAccountNumber(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return new AccountNumber(scanner.nextLine().trim());
            } catch (IllegalArgumentException e) {
                System.out.println("РћС€РёР±РєР°: РЅРѕРјРµСЂ СЃС‡С‘С‚Р° РґРѕР»Р¶РµРЅ СЃРѕСЃС‚РѕСЏС‚СЊ РёР· 10 С†РёС„СЂ.");
            }
        }
    }

    private static double readDouble(Scanner scanner) {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.print("Р’РІРµРґРёС‚Рµ С‡РёСЃР»Рѕ: ");
            }
        }
    }

    private static int readInt(Scanner scanner) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Р’РІРµРґРёС‚Рµ С†РµР»РѕРµ С‡РёСЃР»Рѕ: ");
            }
        }
    }
}
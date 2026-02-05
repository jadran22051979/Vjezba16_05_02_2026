package org.example;

import org.example.model.Account;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        kreiranjeRacuna("Matej", new BigDecimal("1000.44"));
        kreiranjeRacuna("Luka", new BigDecimal("983.045"));


        transferSredstava("Matej", "Luka", new BigDecimal("300.00"));


        provjeraStanjaRacuna("Matej");
        provjeraStanjaRacuna("Luka");

        // Zatvaranje Hibernate SessionFactory
        HibernateUtil.shutdown();
    }

    // Metoda za kreiranje novog računa
    public static void kreiranjeRacuna(String username, BigDecimal initialBalance) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            Account account = new Account(username, initialBalance);
            session.persist(account);
            transaction.commit();
            System.out.println("Kreiran račun s ID: " + account.getId());
        }
    }

    // Metoda za transfer novca s jednog računa na drugi
    public static void transferSredstava(String senderUsername, String receiverUsername, BigDecimal amount) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            Account senderAccount = session.createQuery(
                            "FROM Account WHERE username = :username", Account.class)
                    .setParameter("username", senderUsername)
                    .uniqueResult();

            Account receiverAccount = session.createQuery(
                            "FROM Account WHERE username = :username", Account.class)
                    .setParameter("username", receiverUsername)
                    .uniqueResult();

            if (senderAccount == null || receiverAccount == null) {
                System.out.println("Barem 1 od računa nije pronađen!");
                transaction.rollback();
                return;
            }

            if (senderAccount.getBalance().compareTo(amount) >= 0) {
                // Ažuriranje stanja računa
                senderAccount.setBalance(senderAccount.getBalance().subtract(amount));
                receiverAccount.setBalance(receiverAccount.getBalance().add(amount));
                session.merge(senderAccount);
                session.merge(receiverAccount);

                transaction.commit();
                System.out.println("Transfer sredstava uspješan!");
            } else {
                transaction.rollback();
                System.out.println("Nedovoljno sredstava.Transfer nije napravljen");
            }
        }
    }

    // Metoda za provjeru stanja računa
    public static void provjeraStanjaRacuna(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Account account = session.createQuery(
                            "FROM Account WHERE username = :username", Account.class)
                    .setParameter("username", username)
                    .uniqueResult();

            if (account != null) {
                System.out.println(username + " stanje: " + account.getBalance());
            } else {
                System.out.println("Račun nije pronađen.");
            }
        }
    }
}

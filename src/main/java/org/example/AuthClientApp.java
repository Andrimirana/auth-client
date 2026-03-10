package org.example;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Client Java Swing pour le serveur d'authentification.
 * ATTENTION : Cette implementation est volontairement dangereuse
 * et ne doit jamais etre utilisee en production.
 */
public class AuthClientApp extends JFrame {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final String BASE_URL = "http://localhost:8080";

    // Champs du formulaire
    private JTextField emailField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JTabbedPane tabbedPane;

    public AuthClientApp() {
        setTitle("Auth Client - TP1");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        tabbedPane = new JTabbedPane();

        // Onglet Connexion
        tabbedPane.addTab("Connexion", buildLoginPanel());

        // Onglet Inscription
        tabbedPane.addTab("Inscription", buildRegisterPanel());

        // Status en bas
        statusLabel = new JLabel("Pret", SwingConstants.CENTER);
        statusLabel.setForeground(Color.BLUE);

        add(tabbedPane, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        emailField = new JTextField();
        passwordField = new JPasswordField();

        panel.add(new JLabel("Email :"));
        panel.add(emailField);
        panel.add(new JLabel("Mot de passe :"));
        panel.add(passwordField);

        JButton loginBtn = new JButton("Se connecter");
        loginBtn.addActionListener(e -> doLogin());
        panel.add(new JLabel());
        panel.add(loginBtn);

        JButton meBtn = new JButton("Acceder a /api/me");
        meBtn.addActionListener(e -> doMe());
        panel.add(new JLabel());
        panel.add(meBtn);

        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField regEmailField = new JTextField();
        JPasswordField regPasswordField = new JPasswordField();

        panel.add(new JLabel("Email :"));
        panel.add(regEmailField);
        panel.add(new JLabel("Mot de passe (min 4) :"));
        panel.add(regPasswordField);

        JButton registerBtn = new JButton("S'inscrire");
        registerBtn.addActionListener(e -> {
            String email = regEmailField.getText();
            String password = new String(regPasswordField.getPassword());
            // Validation côté client
            if (email.isBlank() || !email.contains("@")) {
                setStatus("Email invalide", Color.RED);
                return;
            }
            if (password.length() < 4) {
                setStatus("Mot de passe trop court (min 4)", Color.RED);
                return;
            }
            doRegister(email, password);
        });
        panel.add(new JLabel());
        panel.add(registerBtn);

        return panel;
    }

    private void doLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        // Validation côté client (dupliquée côté serveur)
        if (email.isBlank() || !email.contains("@")) {
            setStatus("Email invalide", Color.RED);
            return;
        }
        if (password.length() < 4) {
            setStatus("Mot de passe trop court", Color.RED);
            return;
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/auth/login?email="
                            + email + "&password=" + password))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                setStatus("Connexion reussie !", Color.GREEN);
            } else {
                setStatus("Echec connexion : " + response.statusCode(), Color.RED);
            }
        } catch (IOException | InterruptedException ex) {
            setStatus("Erreur : serveur inaccessible", Color.RED);
        }
    }

    private void doRegister(String email, String password) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/auth/register?email="
                            + email + "&password=" + password))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                setStatus("Inscription reussie !", Color.GREEN);
            } else if (response.statusCode() == 409) {
                setStatus("Email deja utilise", Color.RED);
            } else {
                setStatus("Erreur : " + response.statusCode(), Color.RED);
            }
        } catch (IOException | InterruptedException ex) {
            setStatus("Erreur : serveur inaccessible", Color.RED);
        }
    }

    private void doMe() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/me"))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                setStatus("Acces autorise : " + response.body(), Color.GREEN);
            } else {
                setStatus("Acces refuse : " + response.statusCode(), Color.RED);
            }
        } catch (IOException | InterruptedException ex) {
            setStatus("Erreur : serveur inaccessible", Color.RED);
        }
    }

    private void setStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AuthClientApp().setVisible(true);
        });
    }
}
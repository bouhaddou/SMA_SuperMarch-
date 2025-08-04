package sma;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;
import jade.core.Runtime;

public class Main {
    static ContainerController cc;
    static SupermarketGUI gui;

    public static void main(String[] args) {
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        cc = rt.createMainContainer(p);

        // GUI
        gui = new SupermarketGUI();
        gui.setVisible(true);
        gui.log("Lancement du système...");

        try {
            cc.createNewAgent("Shelf1", "ShelfAgent", null).start();
            cc.createNewAgent("Cashier", "CashierAgent", null).start();
            cc.createNewAgent("Manager", "ManagerAgent", null).start();
            launchClientAgent();  // Un client par défaut
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Méthode pour ajouter un client dynamiquement depuis GUI
    public static void launchClientAgent() {
        try {
            String clientName = "Client" + System.currentTimeMillis();
            AgentController client = cc.createNewAgent(clientName, "ClientAgent", null);
            client.start();
            gui.log("Nouveau client lancé : " + clientName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void log(String message) {
        if (gui != null) gui.log(message);
    }
}

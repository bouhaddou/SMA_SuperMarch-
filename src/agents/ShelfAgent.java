package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import gui.SupermarcheGUI;
import java.util.HashMap;
import java.util.Map;

public class ShelfAgent extends Agent {
    private Map<String, Integer> stock;

    @Override
    protected void setup() {
        stock = new HashMap<>();
        stock.put("Produit-1", 5);
        stock.put("Produit-2", 3);
        stock.put("Produit-3", 7);
        
        System.out.println(getLocalName() + " prêt avec stock initial.");
        updateStockGUI();

        addBehaviour(new CyclicBehaviour() {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    String contenu = msg.getContent();
                    System.out.println(getLocalName() + " a reçu : " + contenu);
                    
                    if (contenu.contains("Produit")) {
                        String produit = contenu.trim();
                        if (stock.containsKey(produit) && stock.get(produit) > 0) {
                            stock.put(produit, stock.get(produit) - 1);
                            System.out.println("Produit livré : " + produit);
                        } else {
                            System.out.println("Produit en rupture : " + produit);
                        }
                        updateStockGUI();
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void updateStockGUI() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            sb.append(entry.getKey()).append(" : ").append(entry.getValue()).append("\n");
        }
        SupermarcheGUI.updateStock(sb.toString());
    }
}
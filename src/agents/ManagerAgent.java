package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;

import java.util.HashMap;
import java.util.Map;

import gui.SupermarcheGUI;

public class ManagerAgent extends Agent {

    private Map<String, Integer> alertes = new HashMap<>();

    @Override
    protected void setup() {
        

        addBehaviour(new CyclicBehaviour() {
            public void action() {
                // System.out.println(getLocalName() + " supervise le supermarché.");
                // SupermarcheGUI.log(getLocalName() + " supervise le supermarché.");
                ACLMessage msg = receive();
                if (msg != null && msg.getPerformative() == ACLMessage.INFORM &&
                    msg.getContent().startsWith("Stock faible")) {

                    String contenu = msg.getContent();
                    String rayon = msg.getSender().getLocalName();
                    String produit = contenu.split(" ")[3];

                    alertes.put(rayon, alertes.getOrDefault(rayon, 0) + 1);

                    if (alertes.get(rayon) >= 2) {
                        ACLMessage commande = new ACLMessage(ACLMessage.REQUEST);
                        commande.addReceiver(new AID(rayon, AID.ISLOCALNAME));
                        commande.setContent("Réapprovisionner " + produit + " 5");
                        send(commande);
                        alertes.put(rayon, 0);
                        System.out.println("Réapprovisionnement ordonné pour " + produit);
                        SupermarcheGUI.log("Réapprovisionnement ordonné pour " + produit);

                    }

                } else {
                    block();
                }
            }
        });
    }

    @Override
    protected void takeDown() {
        SupermarcheGUI.log(getLocalName() + " termine la supervision.");
        System.out.println(getLocalName() + " termine la supervision.");
    }
}

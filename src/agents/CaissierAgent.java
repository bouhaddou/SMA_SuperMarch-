package agents;

import gui.SupermarcheGUI;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class CaissierAgent extends Agent {

    private double montantTotal = 0;
    private int clientsServis = 0;

    @Override
    protected void setup() {

      

        addBehaviour(new CyclicBehaviour() {
            public void action() {
                // System.out.println(getLocalName() + " est prêt à encaisser.");
                // SupermarcheGUI.log(getLocalName() + " est prêt à encaisser.");
                ACLMessage msg = receive();
                if (msg != null && msg.getContent().equals("payer")) {
                    String client = msg.getSender().getLocalName();
                    double montant = 50 + Math.random() * 100;

                    montantTotal += montant;
                    clientsServis++;

                    System.out.println("💰 Paiement reçu de " + client + " : " + montant + " DH");
                    System.out.println("🧾 Total encaissé : " + montantTotal + " | Clients : " + clientsServis);
                    SupermarcheGUI.log("💰 Paiement reçu de " + client + " : " + montant + " DH");
                    SupermarcheGUI.log("🧾 Total encaissé : " + montantTotal + " | Clients : " + clientsServis);
                    ACLMessage reply = msg.createReply();
                    reply.setPerformative(ACLMessage.CONFIRM);
                    reply.setContent("Paiement confirmé.");
                    send(reply);
                } else {
                    block();
                }
            }
        });
    }

    @Override
    protected void takeDown() {
        System.out.println(getLocalName() + " ferme la caisse.");
        SupermarcheGUI.log(getLocalName() + " ferme la caisse.");


    }
}

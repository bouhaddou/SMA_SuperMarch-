package agents;

import jade.core.Agent;
import jade.core.behaviours.SequentialBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;

import java.util.ArrayList;
import java.util.List;
import gui.*;
public class ClientAgent extends Agent {

    private String idClient;
    private List<String> panier;

    @Override
    protected void setup() {
        idClient = getLocalName();
        panier = new ArrayList<>();
        SupermarcheGUI.log(idClient + " est prêt.");
        System.out.println(idClient + " est prêt.");

        SequentialBehaviour comportement = new SequentialBehaviour();

        // Étape 1 : Choisir un produit et envoyer une demande
        comportement.addSubBehaviour(new OneShotBehaviour() {
            public void action() {
                String produit = "Produit-" + ((int)(Math.random() * 3) + 1);
                panier.add(produit);
                System.out.println(idClient + " veut acheter : " + produit);
                SupermarcheGUI.log(idClient + " veut acheter : " + produit);


                ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
                msg.addReceiver(new AID("ShelfAgent", AID.ISLOCALNAME));
                msg.setContent("Demande de : " + produit);
                send(msg);
            }
        });

        
        comportement.addSubBehaviour(new OneShotBehaviour() {
            public void action() {
                ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
                msg.addReceiver(new AID("CaissierAgent", AID.ISLOCALNAME));
                msg.setContent("payer");
                send(msg);
                System.out.println(idClient + " se dirige vers la caisse.");
                SupermarcheGUI.log(idClient + " se dirige vers la caisse.");

            }
        });

        addBehaviour(comportement);

        // Comportement pour écouter les réponses
        addBehaviour(new CyclicBehaviour() {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    System.out.println(idClient + " a reçu : " + msg.getContent() + " de " + msg.getSender().getLocalName());
                    SupermarcheGUI.log(idClient + " a reçu : " + msg.getContent() + " de " + msg.getSender().getLocalName());
                } else {
                    block();
                }
            }
        });
    }

    @Override
    protected void takeDown() {
        System.out.println(idClient + " quitte le supermarché.");
    }
}

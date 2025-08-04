package agents;

import gui.SupermarcheGUI;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class RayanAgent extends Agent {

    @Override
    protected void setup() {

        addBehaviour(new CyclicBehaviour() {
            public void action() {
                // System.out.println(getLocalName() + " prêt à assister les clients.");
                // SupermarcheGUI.log(getLocalName() + " prêt à assister les clients.");
                ACLMessage msg = receive();
                if (msg != null && msg.getPerformative() == ACLMessage.REQUEST &&
                    msg.getContent().equalsIgnoreCase("aide")) {

                    String client = msg.getSender().getLocalName();
                    System.out.println(" Assistance au client " + client);
                    SupermarcheGUI.log(" Assistance au client " + client);

                    ACLMessage reply = msg.createReply();
                    reply.setPerformative(ACLMessage.INFORM);
                    reply.setContent("Je vous guide vers le bon rayon !");
                    send(reply);
                } else {
                    block();
                }
            }
        });
    }

    @Override
    protected void takeDown() {
        System.out.println(getLocalName() + " termine son aide.");
        SupermarcheGUI.log(getLocalName() + " termine son aide.");

    }
}

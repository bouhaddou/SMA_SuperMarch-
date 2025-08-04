package main;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentContainer;
import jade.core.Runtime;

public class MainContainer {
    public static void main(String[] args) {
        // Initialiser JADE
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        p.setParameter(Profile.GUI, "true"); // Lancer avec GUI JADE
        AgentContainer mainContainer = rt.createMainContainer(p);
        new gui.SupermarcheGUI(mainContainer);
    }
}

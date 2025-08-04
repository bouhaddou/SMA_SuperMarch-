package gui;


import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;
import jade.core.AID;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.lang.acl.ACLMessage;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


public class SupermarcheGUI extends JFrame {

    /* ===================== Composants Swing ===================== */
    private static JTextArea logArea;       // zone de log des messages
    private static JTextArea stockArea;    // zone d'affichage du stock
    private final JTextField produitField; // champ pour demander un produit

    /* ===================== JADE ===================== */
    private final AgentContainer container;
    private int compteurClient = 1;

    /* ===================== Constructeur ===================== */
    public SupermarcheGUI(AgentContainer container) {
        this.container = container;

        setTitle(" Supermarché -- Interface de gestion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        /* ---------- En-tête ---------- */
        JLabel titre = new JLabel("Interface de gestion du supermarché", SwingConstants.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));
        add(titre, BorderLayout.NORTH);

        /* ---------- Panneau de contrôle (gauche) ---------- */
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        JButton btnLancerAgents = new JButton("Lancer les agents permanents");
        JButton btnAjoutClient = new JButton("➕ Ajouter un client");
        produitField = new JTextField();

 

        controlPanel.add(btnLancerAgents);
        controlPanel.add(Box.createVerticalStrut(8));
        controlPanel.add(btnAjoutClient);
        controlPanel.add(Box.createVerticalStrut(16));
        controlPanel.add(produitField);
        controlPanel.add(Box.createVerticalStrut(4));

        add(controlPanel, BorderLayout.WEST);

        /* ---------- Zone de log (bas) ---------- */
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Messages échangés"));
        logScroll.setPreferredSize(new Dimension(getWidth(), 180));
        add(logScroll, BorderLayout.SOUTH);

        /* ---------- Zone stock (droite) ---------- */
        stockArea = new JTextArea();
        stockArea.setEditable(false);
        stockArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane stockScroll = new JScrollPane(stockArea);
        stockScroll.setBorder(BorderFactory.createTitledBorder("Stock en temps réel"));
        stockScroll.setPreferredSize(new Dimension(220, getHeight()));
        add(stockScroll, BorderLayout.EAST);

        /* ---------- Actions des boutons ---------- */
        btnLancerAgents.addActionListener(e -> lancerAgentsPermanents());
        btnAjoutClient.addActionListener(e -> ajouterClient());

        setVisible(true);
    }



    /** Ajoute une ligne dans la zone de log (appelé par les agents). */
    public static void log(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }

    /** Met à jour la zone de stock (appelé par ShelfAgent). */
    public static void updateStock(String stockText) {
        SwingUtilities.invokeLater(() -> stockArea.setText(stockText));
    }

   
  

    // Lance Caissier, Shelf, Manager, Rayan 
    private void lancerAgentsPermanents() {
        try {
            creerEtLancer("CaissierAgent", "agents.CaissierAgent");
            creerEtLancer("ShelfAgent", "agents.ShelfAgent");
            creerEtLancer("ManagerAgent", "agents.ManagerAgent");
            creerEtLancer("RayanAgent", "agents.RayanAgent");
            creerEtLancer("sniffer", "jade.tools.sniffer.Sniffer");

                } catch (Exception ex) {
                    log(" Erreur lancement agents permanents : " + ex.getMessage());
                }
            }

    // Ajoute un nouveau client dynamique 
    Runtime rt = Runtime.instance();
    Profile p = new ProfileImpl();
   
    AgentContainer mainContainer = rt.createMainContainer(p);
    private void ajouterClient() {
        String nomClient = "Client" + compteurClient++;
        try {
            creerEtLancer(nomClient, "agents.ClientAgent");
            String[] nomsAgents = {"Client1", "ShelfAgent", "CaissierAgent", "ManagerAgent", "RayanAgent"};
            
            connecterAgentsAuSniffer(nomsAgents);

        } catch (Exception ex) {
            log("Erreur création " + nomClient);
        }
    }

    private void connecterAgentsAuSniffer(String[] nomsAgents) {
    try {
        AID snifferAID = new AID("sniffer", AID.ISLOCALNAME);
        ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
        msg.addReceiver(snifferAID);
        msg.setOntology("Sniffer-on");
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < nomsAgents.length; i++) {
            sb.append(nomsAgents[i]);
            if (i < nomsAgents.length - 1) sb.append(" ");
        }
        sb.append(")");
        msg.setContent(sb.toString());
        container.getPlatformController().getAgent("sniffer").putO2AObject(msg, AgentController.ASYNC);
    } catch (Exception e) {
        log("❌ Erreur de connexion des agents au Sniffer : " + e.getMessage());
    }
}


    // Helper pour créer/lancer un agent si pas déjà présent
    private void creerEtLancer(String name, String className) throws StaleProxyException {
        AgentController ac = container.createNewAgent(name, className, null);
        ac.start();
        log(" Agent " + name + " lancé.");
    }

  

    // Permet de lancer la GUI seule (à des fins de test)
    public static void main(String[] args) {
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        p.setParameter(Profile.GUI, "true");
        p.setParameter(Profile.MTPS, "jade.mtp.http.MessageTransportProtocol(http://127.0.0.1:7778)");
        p.setParameter(Profile.LOCAL_HOST, "127.0.0.1");
        p.setParameter(Profile.LOCAL_PORT, "1099");
    
        AgentContainer cont = rt.createMainContainer(p);
        SwingUtilities.invokeLater(() -> new SupermarcheGUI(cont));
       
    }
}
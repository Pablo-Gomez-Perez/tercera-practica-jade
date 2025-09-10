import jade.core.Agent;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.behaviours.OneShotBehaviour;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.wrapper.*;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;
import java.util.Scanner;

public class App {
    // Agente que envía datos al segundo agente
    public static class SenderAgent extends Agent {
        @Override
        protected void setup() {
            System.out.println("Agente 1 listo. Introduce un mensaje para enviarlo:");
            addBehaviour(new OneShotBehaviour() {
                @Override
                public void action() {
                    Scanner scanner = new Scanner(System.in);
                    String input = scanner.nextLine();
                    ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
                    msg.addReceiver(new jade.core.AID("ReceiverAgent", jade.core.AID.ISLOCALNAME));
                    msg.setContent(input);
                    send(msg);
                    System.out.println("Mensaje enviado: " + input);
                }
            });
            addBehaviour(new CyclicBehaviour() {
                @Override
                public void action() {
                    ACLMessage reply = receive();
                    if (reply != null) {
                        System.out.println("Respuesta recibida: " + reply.getContent());
                        doDelete();
                    } else {
                        block();
                    }
                }
            });
        }
    }

    // Agente que recibe el mensaje y responde
    public static class ReceiverAgent extends Agent {
        @Override
        protected void setup() {
            System.out.println("Agente 2 esperando mensajes...");
            addBehaviour(new CyclicBehaviour() {
                @Override
                public void action() {
                    ACLMessage msg = receive();
                    if (msg != null) {
                        System.out.println("Mensaje recibido: " + msg.getContent());
                        ACLMessage reply = msg.createReply();
                        reply.setContent("Mensaje recibido: " + msg.getContent() + " - Respuesta confirmada.");
                        send(reply);
                        doDelete();
                    } else {
                        block();
                    }
                }
            });
        }
    }

    // Clase para iniciar la plataforma JADE y los agentes con GUI habilitada
    public static void main(String[] args) {
        jade.core.Runtime rt = jade.core.Runtime.instance();
        rt.setCloseVM(true);
        jade.core.Profile p = new jade.core.ProfileImpl();
        p.setParameter(jade.core.Profile.GUI, "true");
        AgentContainer container = rt.createMainContainer(p);
        try {
            AgentController receiver = container.createNewAgent("ReceiverAgent", ReceiverAgent.class.getName(), null);
            receiver.start();

            Thread.sleep(2000);

            AgentController sender = container.createNewAgent("SenderAgent", SenderAgent.class.getName(), null);
            sender.start();
        } catch (StaleProxyException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}

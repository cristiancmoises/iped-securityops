import javax.swing.*;
import java.awt.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebView;

public final class PanelLifecycle {
    public static void main(String[] args) throws Exception {
        AtomicInteger n = new AtomicInteger(0);
        Thread.setDefaultUncaughtExceptionHandler((t,e)-> {
            n.incrementAndGet(); System.err.println("UNCAUGHT "+t.getName()); e.printStackTrace();
        });
        JFrame[] frame = new JFrame[1];
        JFXPanel[] panels = new JFXPanel[6];
        SwingUtilities.invokeAndWait(()->{
            frame[0] = new JFrame("Synthetic panel lifecycle");
            frame[0].setLayout(new GridLayout(2,3));
            for(int i=0;i<panels.length;i++) {
                panels[i]=new JFXPanel();
                frame[0].add(panels[i]);
            }
            frame[0].setSize(1000,700);
            frame[0].setVisible(true);
        });
        Platform.setImplicitExit(false);
        CountDownLatch ready = new CountDownLatch(panels.length);
        Platform.runLater(()->{
            for (JFXPanel p : panels) {
                WebView view=new WebView();
                view.getEngine().setJavaScriptEnabled(false);
                view.getEngine().getLoadWorker().stateProperty().addListener((o,a,b)->{
                    if(b==javafx.concurrent.Worker.State.SUCCEEDED) ready.countDown();
                });
                view.getEngine().loadContent("<html><body>synthetic marker</body></html>");
                p.setScene(new Scene(new StackPane(view)));
            }
        });
        if(!ready.await(15,TimeUnit.SECONDS)) throw new AssertionError("DOM not loaded");
        SwingUtilities.invokeAndWait(()->{
            frame[0].setSize(1060,720);
            frame[0].validate();
        });
        if(args[0].equals("detach")) {
            CountDownLatch done=new CountDownLatch(1);
            Platform.runLater(()-> {
                for(JFXPanel p:panels) p.setScene(null);
                done.countDown();
            });
            if(!done.await(10,TimeUnit.SECONDS)) throw new AssertionError("detach timeout");
        }
        SwingUtilities.invokeAndWait(()->{
            frame[0].getContentPane().removeAll();
            frame[0].dispose();
        });
        CountDownLatch done=new CountDownLatch(1);
        Platform.runLater(done::countDown);
        if(!done.await(10,TimeUnit.SECONDS)) throw new AssertionError("FX drain timeout");
        Thread.sleep(1500);
        System.out.println("PANEL_LIFECYCLE_RESULT="+args[0]+" uncaught="+n.get());
        Platform.exit();
        System.exit(n.get()==0?0:2);
    }
}

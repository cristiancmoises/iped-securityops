package iped.app.ui;
import java.awt.*;
import java.awt.event.WindowEvent;
import java.lang.reflect.Field;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.*;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import iped.geo.impl.MapViewer;
import iped.geo.impl.AppMapPanel;
import iped.geo.AbstractMapCanvas;
import iped.geo.kml.KMLResult;
import bibliothek.gui.dock.common.DefaultSingleCDockable;
public final class CtGeoGuiProbe {
 static Object field(Object o,String name) throws Exception {
  Field f=o.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(o);
 }
 public static void main(String[] args) {
  new Thread(() -> AppMain.main(new String[]{"--nologfile"}),"iped-start").start();
  SwingUtilities.invokeLater(()->{
   final boolean[] opened={false},queued={false};
   Timer timer=new Timer(500,null);
   timer.addActionListener(e->{
    try {
     var app=App.get();if(app==null||!app.isShowing()||app.getResultsTable()==null||app.getResultsTable().getRowCount()==0)return;
     var v=app.getResultSetViewers().stream().filter(x->x instanceof MapViewer).findFirst().orElseThrow();
     MapViewer map=(MapViewer)v; AppMapPanel panel=(AppMapPanel)map.getPanel();
     if(!opened[0]) {
      DefaultSingleCDockable dock=(DefaultSingleCDockable)field(map,"dockable");
      dock.setVisible(true);dock.toFront();panel.updateMap();opened[0]=true;
      System.out.println("MAP_DOCK_OPENED");
     }
     KMLResult kml=(KMLResult)field(panel,"kmlResult");
     AbstractMapCanvas canvas=(AbstractMapCanvas)field(panel,"browserCanvas");
     if(kml==null||kml.getItemsWithGPS()<1||!canvas.isLoaded()||queued[0])return;
     WebEngine engine=(WebEngine)field(canvas,"webEngine");if(engine==null)return;
     queued[0]=true;
     Platform.runLater(()->{
      try {
       Object v1=engine.executeScript("typeof L==='object' ? L.version : 'missing'");
       Object v2=engine.executeScript("typeof track");
       if(!"1.9.4".equals(v1)||!"object".equals(v2)){System.out.println("MAP_NOT_READY "+v1+" "+v2);queued[0]=false;return;}
       System.out.println("GEO_GUI_LEAFLET_PASS version="+v1+" items="+kml.getItemsWithGPS());
       SwingUtilities.invokeLater(()->{try{ImageIO.write(new Robot().createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize())),"png",Path.of(args[0],"map.png").toFile());}catch(Exception x){throw new RuntimeException(x);}timer.stop();app.dispatchEvent(new WindowEvent(app,WindowEvent.WINDOW_CLOSING));});
      }catch(Exception x){x.printStackTrace();queued[0]=false;}
     });
    }catch(Exception x){x.printStackTrace();timer.stop();System.exit(2);}
   });timer.start();
  });
 }
}

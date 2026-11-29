import java.awt.dnd.*;
import java.awt.datatransfer.*;
import java.io.File;
import java.util.List;
import javax.swing.*;

public class DragDrop {

    /**
     * Enables drag-and-drop for a Swing component (like JLabel).
     * Calls Main.uploadAndDetect(File) automatically when a file is dropped.
     */
    public static void enableDragDrop(JComponent component) {
        new DropTarget(component, DnDConstants.ACTION_COPY_OR_MOVE, new DropTargetListener() {

            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                dtde.acceptDrag(DnDConstants.ACTION_COPY);
            }

            @Override
            public void dragOver(DropTargetDragEvent dtde) {}

            @Override
            public void dropActionChanged(DropTargetDragEvent dtde) {}

            @Override
            public void dragExit(DropTargetEvent dte) {}

            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    Transferable transferable = dtde.getTransferable();
                    if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        dtde.acceptDrop(DnDConstants.ACTION_COPY);

                        List<File> droppedFiles = (List<File>) transferable
                                .getTransferData(DataFlavor.javaFileListFlavor);

                        for (File file : droppedFiles) {
                            // Call your unified uploadAndDetect method
                            Main.uploadAndDetect(file);
                        }

                        dtde.dropComplete(true);
                    } else {
                        dtde.rejectDrop();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(component, "Error during drag-and-drop: " + ex.getMessage());
                }
            }
        }, true, null);
    }
}

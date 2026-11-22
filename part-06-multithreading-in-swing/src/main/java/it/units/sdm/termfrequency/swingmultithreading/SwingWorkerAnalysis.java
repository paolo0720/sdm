package it.units.sdm.termfrequency.swingmultithreading;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.concurrent.ExecutionException;

import static it.units.sdm.termfrequency.TermFrequencyBuilder.getByFrequency;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;

public class SwingWorkerAnalysis {

    private JButton analyzeButton;
    private DefaultTableModel tableModel;

    private void buildAndShow() {
        JTable analysisTable;
        JPanel topPanel = new JPanel();
        analyzeButton = new JButton("Analyze");
        topPanel.add(analyzeButton);

        List<Class<?>> columnClasses = List.of(String.class, Integer.class);
        tableModel = new DefaultTableModel(new Vector<>(List.of("Term", "Frequency")), 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnClasses.get(columnIndex);
            }
        };
        analysisTable = new JTable(tableModel);
        analysisTable.setAutoCreateRowSorter(true);

        analyzeButton.addActionListener(_ -> {
            analyzeButton.setEnabled(false);
            new SwingWorker<Map<String, Integer>, Void>() {
                @Override
                protected Map<String, Integer> doInBackground() throws Exception {
                    return getByFrequency("TheReturnOfSherlockHolmes");
                }

                @Override
                protected void done() {
                    try {
                        Map<String, Integer> byFrequency = get();
                        tableModel.setRowCount(0);
                        byFrequency.forEach((key, value) -> tableModel.addRow(new Object[]{key, value}));
                        analyzeButton.setEnabled(true);
                    } catch (InterruptedException | ExecutionException e) {
                        throw new RuntimeException(e);
                    }
                }
            }.execute();
        });

        JFrame frame = new JFrame("SwingWorker Term Frequency Analysis");
        frame.setDefaultCloseOperation(EXIT_ON_CLOSE);
        frame.getContentPane().add(topPanel, BorderLayout.NORTH);
        frame.getContentPane().add(new JScrollPane(analysisTable), BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);

        GraphicsEnvironment graphicsEnvironment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] graphicsDevices = graphicsEnvironment.getScreenDevices();
        if (graphicsDevices.length > 1) {
            frame.setLocation(graphicsDevices[1].getDefaultConfiguration().getBounds().x, frame.getY());
        }
    }


    static void main() throws UnsupportedLookAndFeelException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        SwingUtilities.invokeLater(() -> {
            new SwingWorkerAnalysis().buildAndShow();
        });
    }
}

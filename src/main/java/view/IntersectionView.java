package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;

import controller.SelectorEditor;
import model.Intersection;

public class IntersectionView extends JPanel {
    Intersection intersection;
    private SelectorEditor selectorEditor;

    public IntersectionView(Intersection intersection) {
        setLayout(new BorderLayout());
        this.selectorEditor = SelectorEditor.getInstance();
        this.intersection = intersection;
        setBackground(Color.DARK_GRAY);
        setBorder(BorderFactory.createLineBorder(Color.black));

    }

    public Intersection getIntersection() {
        return intersection;
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
        if (!intersection.isSelected()){
            gc.setColor(Color.GRAY);
        }
        else{
            gc.setColor(Color.RED);
        }
        gc.drawRect((int) intersection.getX(), (int) intersection.getY(), 150, 150);

    }

    

}

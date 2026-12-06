package com.infinitygym.util;

import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;

/**
 * Componente visual de anillo circular luminoso para tarjetas KPI.
 * Optimizado sin DropShadow/GaussianBlur: utiliza un halo vectorial semitransparente
 * (doble Arc) con costo FBO cero para máximo rendimiento GPU 3D.
 */
public class CircularProgressKPI extends StackPane {

    private final Arc haloArc;
    private final Arc progressArc;
    private final Label centerLabel;

    public CircularProgressKPI(double radius, String strokeHex, boolean showCenterText) {
        setPrefSize(radius * 2 + 16, radius * 2 + 16);
        setMinSize(radius * 2 + 16, radius * 2 + 16);
        setMaxSize(radius * 2 + 16, radius * 2 + 16);

        Circle track = new Circle(0, 0, radius);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.rgb(255, 255, 255, 0.12));
        track.setStrokeWidth(5.5);

        // Halo vectorial exterior sin blur (cero FBO)
        haloArc = new Arc(0, 0, radius, radius, 90, -240);
        haloArc.setType(ArcType.OPEN);
        haloArc.setFill(Color.TRANSPARENT);
        haloArc.setStroke(Color.web(strokeHex, 0.28));
        haloArc.setStrokeWidth(11.5);
        haloArc.setStrokeLineCap(StrokeLineCap.ROUND);

        // Arco principal nítido
        progressArc = new Arc(0, 0, radius, radius, 90, -240);
        progressArc.setType(ArcType.OPEN);
        progressArc.setFill(Color.TRANSPARENT);
        progressArc.setStroke(Color.web(strokeHex));
        progressArc.setStrokeWidth(5.5);
        progressArc.setStrokeLineCap(StrokeLineCap.ROUND);

        Group ringGroup = new Group(track, haloArc, progressArc);

        centerLabel = new Label("");
        centerLabel.getStyleClass().add("kpi-ring-text");
        centerLabel.setVisible(showCenterText);

        getChildren().addAll(ringGroup, centerLabel);
    }

    public void setProgress(double fraction, String text) {
        double clamped = Math.max(0.05, Math.min(1.0, fraction));
        double sweep = -360.0 * clamped;
        haloArc.setLength(sweep);
        progressArc.setLength(sweep);
        if (text != null) {
            centerLabel.setText(text);
        }
    }
}

// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.ui;
import dev.azzybar.pathbound.internal.Images;
import dev.azzybar.pathbound.internal.Player;

// To use game-over.fxml
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.effect.ColorAdjust;
import javafx.animation.Interpolator;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.PauseTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.KeyValue;
import javafx.util.Duration;

public final class GameOverController {
    // For restarting game
    private final Runnable onNewGame;
    @FXML private TilePane options;

    // Text that shows
    @FXML private Text deathText;

    // Player's scaled up image
    @FXML private ImageView playerView;
    private final Player player;

    // Potential options for user
    @FXML private Button newGame, quit;

    // Constructor to pass in the player
    public GameOverController(Player player, Runnable onNewGame) {
        this.player = player;
        this.onNewGame = onNewGame;
    }

    // Used when player loses in a battle
    public void play() {
        // Slowly grays the player's sprite
        ColorAdjust grayscale = new ColorAdjust();
        grayscale.setSaturation(0);
        playerView.setEffect(grayscale);

        // Creates timeline
        KeyValue grayValue = new KeyValue(grayscale.saturationProperty(), -1.0);
        KeyFrame grayFrame = new KeyFrame(Duration.seconds(3), grayValue);
        Timeline grayTimeline = new Timeline(grayFrame);

        // Makes the text red and opaque
        FadeTransition fadeText = new FadeTransition(Duration.seconds(3.5), deathText);
        fadeText.setFromValue(0);
        fadeText.setToValue(1);
        fadeText.setInterpolator(Interpolator.LINEAR);

        // Reveals options after everything else is shown
        FadeTransition fadeOptions = new FadeTransition(Duration.seconds(2), options);
        fadeOptions.setFromValue(0);
        fadeOptions.setToValue(1);
        fadeOptions.setInterpolator(Interpolator.LINEAR);

        // Pauses briefly before user can use buttons
        SequentialTransition optionsSequence = new SequentialTransition(
            fadeOptions,
            new PauseTransition(Duration.seconds(0.5))
        );
        optionsSequence.setOnFinished(_ -> {
            newGame.setDisable(false);
            quit.setDisable(false);
        });

        // Creates a sequence to play
        SequentialTransition sequence = new SequentialTransition(
            new PauseTransition(Duration.seconds(0.25)),
            grayTimeline,
            new PauseTransition(Duration.seconds(0.5)),
            fadeText,
            new PauseTransition(Duration.seconds(1)),
            optionsSequence
        );
        sequence.play();
    }

    @FXML
    private void onNewGameAction() { onNewGame.run(); }

    @FXML
    private void onQuitAction() { Platform.exit(); }

    @FXML
    public void initialize() {
        // Creates the scaled image
        Image scaledPlayer = Images.scale(player.getSprite().getImage(), 5);
        playerView.setImage(scaledPlayer);
        playerView.setFitWidth(scaledPlayer.getWidth());
        playerView.setFitHeight(scaledPlayer.getHeight());
    }
}

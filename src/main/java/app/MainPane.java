package app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MainPane extends BorderPane {

	private final int ROWS = 2;
	private final int COLS = 5;
	private final int CARD_HEIGHT = 128;
	private final int CARD_WIDTH = 90;
	private final int BOARD_WIDTH = COLS * CARD_WIDTH;
	private final int BOARD_HEIGHT = ROWS * CARD_HEIGHT;
	private final Image BACK_ICON = new Image(
			getClass().getResource("/static/question.png").toExternalForm());
	private final String[] CARD_LIST = {"circle", "hexagram", "square", "star",
			"triangle"};

	private GridPane gamePane;
	private List<Button> gamePaneButtons;
	private List<Card> cardSet;
	private Label lbTop;
	private Label lbScore;
	private IntegerProperty scoreProperty;
	private Button btnRestart = new Button("Restart");
	private boolean gameStartFlag = false;
	private Button btnSelected1;
	private Button btnSelected2;

	public MainPane() {
		loadCards();
		configGamePane();
		configLayout();
		loadCssStyle();

		shuffleCards();
		loadGamePane();
		startGameConfig();
		handleBtnClick();
		handleRestart();
	}

	private void loadCards() {
		cardSet = new ArrayList<Card>();
		for (String name : CARD_LIST) {
			Image cardImage = new Image(getClass()
					.getResource("/static/" + name + ".png").toExternalForm());

			var card = new Card(name, createImageView(cardImage));
			cardSet.add(card);
		}
		/*
		 * O loop abaixo é para lidar com o endereço das imagens, pois não
		 * estavam aparecendo
		 */
		var copias = new ArrayList<Card>();
		for (Card card : cardSet) {
			Image image = card.getImage().getImage();

			var cardCopy = new Card(card.getName(), createImageView(image));
			copias.add(cardCopy);
		}
		cardSet.addAll(copias);
	}
	private void shuffleCards() {
		Collections.shuffle(cardSet);
	}

	private void loadCssStyle() {
		lbScore.getStyleClass().add("game_label");
		lbTop.getStyleClass().add("game_label");
		btnRestart.getStyleClass().add("restart_button");
	}

	private void configLayout() {
		lbTop = new Label("Score");
		scoreProperty = new SimpleIntegerProperty(0);
		lbScore = new Label();
		lbScore.textProperty().bind(scoreProperty.asString());
		var topConteiner = new HBox(lbTop, lbScore);
		topConteiner.setAlignment(Pos.CENTER);
		topConteiner.setSpacing(10);
		setMinSize(BOARD_WIDTH, BOARD_HEIGHT);
		setTop(topConteiner);
		setCenter(gamePane);
		btnRestart.setFocusTraversable(false);
		btnRestart.setMinWidth(BOARD_WIDTH * 0.67);
		setBottom(btnRestart);
		setPadding(new Insets(15));
		BorderPane.setMargin(getTop(), new Insets(10));
		BorderPane.setMargin(getBottom(), new Insets(10));
		setAlignment(lbTop, Pos.BOTTOM_CENTER);
		setAlignment(btnRestart, Pos.BOTTOM_CENTER);
		setAlignment(gamePane, Pos.BOTTOM_CENTER);
	}

	private void configGamePane() {
		gamePane = new GridPane();
		gamePane.setHgap(10);
		gamePane.setVgap(10);
	}

	private void loadGamePane() {
		gamePaneButtons = new ArrayList<Button>();
		for (int i = 0; i < cardSet.size(); i++) {
			var button = new Button();
			button.setMinSize(CARD_WIDTH, CARD_HEIGHT);
			button.setGraphic(cardSet.get(i).getImage());
			button.setFocusTraversable(false);
			button.getStyleClass().add("card_button");
			gamePaneButtons.add(button);
		}
		var cardIterator = gamePaneButtons.iterator();
		for (int i = 0; i < ROWS; i++) {
			for (int j = 0; j < COLS; j++) {
				gamePane.add(cardIterator.next(), j, i);
			}
		}
	}

	private void startGameConfig() {
		btnRestart.setDisable(true);
		KeyFrame kf = new KeyFrame(Duration.seconds(1.5), e -> {
			gamePaneButtons.stream().forEach(btn -> {
				btn.setGraphic(createImageView(BACK_ICON));
			});
		});

		Timeline timeline = new Timeline(kf);
		timeline.play();
		timeline.setOnFinished(e -> {
			gameStartFlag = true;
			btnRestart.setDisable(false);
		});

	}

	private void handleBtnClick() {
		gamePaneButtons.stream().forEach(btn -> {
			btn.setOnAction(e -> {
				if (!gameStartFlag) {
					return;
				}
				ImageView image = (ImageView) btn.getGraphic();
				if (image.getImage().getUrl().equals(BACK_ICON.getUrl())) {
					if (btnSelected1 == null) {
						btnSelected1 = btn;
						int index = gamePane.getChildren().indexOf(btn);
						Card card = cardSet.get(index);
						btn.setGraphic(card.getImage());
					} else if (btnSelected2 == null) {
						btnSelected2 = btn;
						int index = gamePane.getChildren().indexOf(btn);
						Card card = cardSet.get(index);
						btn.setGraphic(card.getImage());
						handleCardEqual();
					}
				}

			});

		});
	}

	private void handleCardEqual() {
		ImageView image1 = (ImageView) btnSelected1.getGraphic();
		ImageView image2 = (ImageView) btnSelected2.getGraphic();
		if (compareImageView(image1, image2)) {
			btnSelected1 = null;
			btnSelected2 = null;
			scoreProperty.set(scoreProperty.get() + 10);
			checkGameEnded();
		} else {
			KeyFrame kf = new KeyFrame(Duration.seconds(1.5), e -> {
				btnSelected1.setGraphic(createImageView(BACK_ICON));
				btnSelected1 = null;
				btnSelected2.setGraphic(createImageView(BACK_ICON));
				btnSelected2 = null;
				if (scoreProperty.get() > 0) {
					scoreProperty.set(scoreProperty.get() - 5);
				}
			});
			Timeline timeline = new Timeline(kf);
			timeline.play();
		}
	}

	private ImageView createImageView(Image image) {
		var imageView = new ImageView(image);
		imageView.setPreserveRatio(true);
		imageView.setSmooth(true);
		imageView.setFitHeight(64);
		imageView.setFitWidth(64);
		return imageView;
	}

	private void checkGameEnded() {
		boolean valor = gamePaneButtons.stream()
				.anyMatch(btn -> compareToBackImage(btn.getGraphic()));
		if(!valor) {
			
			handleGameEndMenu();
		}
	}

	private boolean compareToBackImage(Node node) {
		ImageView image = (ImageView) node;

		if (image.getImage().getUrl().equals(BACK_ICON.getUrl())) {
			return true;
		}
		return false;
	}

	private boolean compareImageView(ImageView image1, ImageView image2) {
		if (image1.getImage().getUrl().equals(image2.getImage().getUrl())) {
			return true;
		} else {
			return false;
		}
	}
	private void handleRestart() {
		btnRestart.setOnAction(e -> {
			restartConfig();
		});
	}
	private void restartConfig() {
		if (!gameStartFlag) {
			return;
		}
		scoreProperty.set(0);
		gameStartFlag = false;
		btnSelected1 = null;
		btnSelected2 = null;
		loadCards();
		configGamePane();
		configLayout();
		loadCssStyle();

		shuffleCards();
		loadGamePane();
		startGameConfig();
		handleBtnClick();
	}
	private void handleGameEndMenu() {
		Alert alert = new Alert(AlertType.CONFIRMATION);
		alert.setHeaderText("The game has ended");
		alert.setContentText("Click OK for another match, or Close to exit the game");
		Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
		stage.getIcons().add(new Image(this.getClass().getResource("/static/puzzle_strategy.png").toExternalForm()));
		alert.getButtonTypes().setAll(ButtonType.OK,ButtonType.CLOSE);
		Optional<ButtonType> result = alert.showAndWait();
		if(result.get() == ButtonType.OK) {
			restartConfig();
		} else if (result.get() == ButtonType.CLOSE) {
			System.exit(1);
		}
	}
}

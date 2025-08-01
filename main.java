import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.text.Text;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TaskTrackerApp extends Application {

    private final List<String> motivationalQuotes = Arrays.asList(
            "Keep pushing forward 💪", "Every day is a fresh start 🌅", "You are unstoppable 🚀",
            "Discipline = Freedom ⚔️", "Make it happen 🔥", "Focus and finish 🎯"
    );

    private final ListView<CheckBox> taskListView = new ListView<>();
    private final Label motivationLabel = new Label();
    private final Label timeLabel = new Label();
    private final Label taskCounterLabel = new Label();

    private int completedTasks = 0;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        TextField taskInput = new TextField();
        taskInput.setPromptText("Enter new task...");

        Button addButton = new Button("Add Task");
        addButton.setOnAction(e -> {
            if (!taskInput.getText().trim().isEmpty()) {
                CheckBox task = new CheckBox(taskInput.getText());
                task.setOnAction(ev -> updateCompletedCount());
                taskListView.getItems().add(task);
                taskInput.clear();
            }
        });

        Button deleteButton = new Button("Delete Done");
        deleteButton.setOnAction(e -> {
            taskListView.getItems().removeIf(CheckBox::isSelected);
            updateCompletedCount();
        });

        HBox inputBox = new HBox(10, taskInput, addButton, deleteButton);
        inputBox.setAlignment(Pos.CENTER);

        VBox leftPane = new VBox(10, new Label("Your Tasks:"), taskListView, inputBox);
        leftPane.setPadding(new Insets(10));
        leftPane.setPrefWidth(300);

        motivationLabel.setWrapText(true);
        motivationLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: darkgreen;");
        VBox rightPane = new VBox(10, new Label("Motivation:"), motivationLabel);
        rightPane.setPadding(new Insets(10));
        rightPane.setPrefWidth(300);

        timeLabel.setStyle("-fx-font-size: 14px;");
        taskCounterLabel.setStyle("-fx-font-size: 14px;");

        HBox topBar = new HBox(20, timeLabel, taskCounterLabel);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER);
        topBar.setStyle("-fx-background-color: lightgray;");

        BorderPane root = new BorderPane();
        root.setLeft(leftPane);
        root.setRight(rightPane);
        root.setTop(topBar);

        Scene scene = new Scene(root, 650, 400);
        stage.setScene(scene);
        stage.setTitle("🔥 Productivity Booster App 🔥");
        stage.show();

        startClock();
        startMotivationLoop();
    }

    private void startClock() {
        Thread clockThread = new Thread(() -> {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss | dd.MM.yyyy.");
            while (true) {
                Platform.runLater(() -> {
                    timeLabel.setText("Time: " + dtf.format(LocalDateTime.now()));
                });
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {}
            }
        });
        clockThread.setDaemon(true);
        clockThread.start();
    }

    private void startMotivationLoop() {
        Thread motivationThread = new Thread(() -> {
            Random random = new Random();
            while (true) {
                String quote = motivationalQuotes.get(random.nextInt(motivationalQuotes.size()));
                Platform.runLater(() -> motivationLabel.setText(quote));
                try {
                    Thread.sleep(30000);
                } catch (InterruptedException ignored) {}
            }
        });
        motivationThread.setDaemon(true);
        motivationThread.start();
    }

    private void updateCompletedCount() {
        completedTasks = (int) taskListView.getItems().stream().filter(CheckBox::isSelected).count();
        taskCounterLabel.setText("Completed: " + completedTasks);
    }
}

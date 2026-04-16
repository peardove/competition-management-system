package com.competition.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import java.io.File; // 需要 File 类

/**
 * 上传资源界面的视图 (View)
 * <p>
 * 用于弹窗显示，包含上传资源所需的表单元素和文件选择按钮。
 */
public class UploadResourceView {

    private final GridPane gridPane;
    private final TextField titleField;
    private final TextArea descriptionArea;
    private final Button chooseFileButton; // 选择文件按钮
    private final Label selectedFileLabel; // 显示已选文件名的标签
    private final Button uploadButton;
    private final Label messageLabel;

    private File selectedFile = null; // 用于存储用户选择的文件

    public UploadResourceView() {
        gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(25, 25, 25, 25));

        Text sceneTitle = new Text("上传新资源");
        sceneTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
        gridPane.add(sceneTitle, 0, 0, 2, 1);

        // --- 标题 ---
        Label titleLabel = new Label("资源标题:");
        gridPane.add(titleLabel, 0, 1);
        titleField = new TextField();
        gridPane.add(titleField, 1, 1);

        // --- 描述 ---
        Label descriptionLabel = new Label("资源描述:");
        gridPane.add(descriptionLabel, 0, 2);
        descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(3);
        gridPane.add(descriptionArea, 1, 2);

        // --- 选择文件 ---
        Label fileLabel = new Label("选择文件:");
        gridPane.add(fileLabel, 0, 3);
        chooseFileButton = new Button("浏览...");
        selectedFileLabel = new Label("未选择文件"); // 初始显示
        HBox fileBox = new HBox(10, chooseFileButton, selectedFileLabel); // 水平排列按钮和标签
        fileBox.setAlignment(Pos.CENTER_LEFT);
        gridPane.add(fileBox, 1, 3);

        // --- 上传按钮 ---
        uploadButton = new Button("确认上传");
        gridPane.add(uploadButton, 1, 4);

        // --- 提示信息 ---
        messageLabel = new Label();
        gridPane.add(messageLabel, 1, 5);
    }

    /**
     * 返回根布局
     */
    public GridPane getRoot() {
        return gridPane;
    }

    // --- 为 Controller 提供访问 UI 控件的 "Getter" 方法 ---

    public TextField getTitleField() {
        return titleField;
    }

    public TextArea getDescriptionArea() {
        return descriptionArea;
    }

    public Button getChooseFileButton() {
        return chooseFileButton;
    }

    public Label getSelectedFileLabel() {
        return selectedFileLabel;
    }

    public Button getUploadButton() {
        return uploadButton;
    }

    public Label getMessageLabel() {
        return messageLabel;
    }

    // --- 提供方法让 Controller 设置和获取选择的文件 ---

    public File getSelectedFile() {
        return selectedFile;
    }

    public void setSelectedFile(File selectedFile) {
        this.selectedFile = selectedFile;
        // 更新标签显示
        if (selectedFile != null) {
            selectedFileLabel.setText(selectedFile.getName());
        } else {
            selectedFileLabel.setText("未选择文件");
        }
    }
}
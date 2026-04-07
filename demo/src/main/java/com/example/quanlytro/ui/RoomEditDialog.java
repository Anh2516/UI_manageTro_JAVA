package com.example.quanlytro.ui;

import com.example.quanlytro.model.Contact;
import com.example.quanlytro.model.Room;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class RoomEditDialog {

    private RoomEditDialog() {}

    public static Optional<Room> show(Room template, boolean isNew) {
        Dialog<Room> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Thêm phòng" : "Sửa phòng");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(16));

        TextField idField = new TextField(template.getId());
        TextField titleField = new TextField(template.getTitle());
        TextField districtField = new TextField(template.getDistrict());
        TextField addressField = new TextField(template.getAddress());
        TextField priceField = new TextField(template.getPrice() > 0 ? String.valueOf((long) template.getPrice()) : "");
        TextField areaField = new TextField(template.getArea() > 0 ? String.valueOf(template.getArea()) : "");
        TextField floorField = new TextField(String.valueOf(template.getFloor()));

        CheckBox availableBox = new CheckBox("Còn trống");
        availableBox.setSelected(template.isAvailable());

        TextArea imagesArea = new TextArea(String.join("\n", template.getImages()));
        imagesArea.setPrefRowCount(3);
        TextArea amenitiesArea = new TextArea(String.join(", ", template.getAmenities()));
        amenitiesArea.setPrefRowCount(2);

        TextArea descArea = new TextArea(template.getDescription());
        descArea.setPrefRowCount(4);
        GridPane.setHgrow(descArea, Priority.ALWAYS);

        TextField phoneField = new TextField(template.getContact().getPhone());
        TextField zaloField = new TextField(template.getContact().getZalo());

        int row = 0;
        grid.addRow(row++, new Label("Mã phòng"), idField);
        grid.addRow(row++, new Label("Tiêu đề"), titleField);
        grid.addRow(row++, new Label("Quận / huyện"), districtField);
        grid.addRow(row++, new Label("Địa chỉ"), addressField);
        grid.addRow(row++, new Label("Giá (VNĐ/tháng)"), priceField);
        grid.addRow(row++, new Label("Diện tích (m²)"), areaField);
        grid.addRow(row++, new Label("Tầng"), floorField);
        grid.addRow(row++, new Label(""), availableBox);
        grid.addRow(row++, new Label("Ảnh (mỗi URL một dòng)"), imagesArea);
        grid.addRow(row++, new Label("Tiện ích (phân cách bởi dấu phẩy)"), amenitiesArea);
        grid.addRow(row++, new Label("Mô tả"), descArea);
        grid.addRow(row++, new Label("SĐT liên hệ"), phoneField);
        grid.addRow(row++, new Label("Zalo"), zaloField);

        if (!isNew) {
            idField.setDisable(true);
        }

        dialog.getDialogPane().setContent(grid);

        final Room[] validated = new Room[1];

        Node okNode = dialog.getDialogPane().lookupButton(ButtonType.OK);
        okNode.addEventFilter(ActionEvent.ACTION, event -> {
            Room built = tryBuildRoom(
                    dialog,
                    isNew,
                    idField,
                    titleField,
                    districtField,
                    addressField,
                    priceField,
                    areaField,
                    floorField,
                    availableBox,
                    imagesArea,
                    amenitiesArea,
                    descArea,
                    phoneField,
                    zaloField);
            if (built == null) {
                event.consume();
            } else {
                validated[0] = built;
            }
        });

        dialog.setResultConverter(button -> button == ButtonType.OK ? validated[0] : null);

        return dialog.showAndWait();
    }

    private static Room tryBuildRoom(
            Dialog<?> dialog,
            boolean isNew,
            TextField idField,
            TextField titleField,
            TextField districtField,
            TextField addressField,
            TextField priceField,
            TextField areaField,
            TextField floorField,
            CheckBox availableBox,
            TextArea imagesArea,
            TextArea amenitiesArea,
            TextArea descArea,
            TextField phoneField,
            TextField zaloField) {

        String id = idField.getText() != null ? idField.getText().trim() : "";
        String title = titleField.getText() != null ? titleField.getText().trim() : "";
        if (id.isEmpty() || title.isEmpty()) {
            alert(dialog, "Mã phòng và tiêu đề không được để trống.");
            return null;
        }

        double price;
        int area;
        int floor;
        try {
            String priceDigits = priceField.getText().replaceAll("[^0-9]", "");
            if (priceDigits.isEmpty()) {
                throw new NumberFormatException();
            }
            price = Double.parseDouble(priceDigits);
        } catch (NumberFormatException e) {
            alert(dialog, "Giá không hợp lệ (chỉ nhập số).");
            return null;
        }
        try {
            area = Integer.parseInt(areaField.getText().trim());
            floor = Integer.parseInt(floorField.getText().trim());
        } catch (NumberFormatException e) {
            alert(dialog, "Diện tích hoặc tầng không hợp lệ.");
            return null;
        }

        List<String> images = Arrays.stream(imagesArea.getText().split("\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        List<String> amenities = Arrays.stream(amenitiesArea.getText().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        Room r = new Room();
        r.setId(id);
        r.setTitle(title);
        r.setDistrict(notBlank(districtField.getText()));
        r.setAddress(notBlank(addressField.getText()));
        r.setPrice(price);
        r.setArea(area);
        r.setFloor(floor);
        r.setAvailable(availableBox.isSelected());
        r.setImages(images);
        r.setAmenities(amenities);
        r.setDescription(notBlank(descArea.getText()));
        r.setContact(new Contact(notBlank(phoneField.getText()), notBlank(zaloField.getText())));
        return r;
    }

    private static String notBlank(String s) {
        if (s == null) {
            return "";
        }
        return s.trim();
    }

    private static void alert(Dialog<?> owner, String message) {
        Alert a = new Alert(Alert.AlertType.WARNING, message, ButtonType.OK);
        a.setHeaderText(null);
        a.initOwner(owner.getDialogPane().getScene().getWindow());
        a.showAndWait();
    }
}

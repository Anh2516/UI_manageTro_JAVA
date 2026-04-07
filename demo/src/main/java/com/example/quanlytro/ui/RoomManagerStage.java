package com.example.quanlytro.ui;

import com.example.quanlytro.model.Room;
import com.example.quanlytro.service.RoomDataService;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class RoomManagerStage {

    private static final NumberFormat MONEY_VI =
            NumberFormat.getInstance(new Locale("vi", "VN"));

    private final Stage stage;

    public RoomManagerStage(Stage stage) {
        this.stage = stage;
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        Label title = new Label("Quản lý phòng trọ");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ObservableList<Room> master = RoomDataService.getInstance().getRooms();

        TextField searchField = new TextField();
        searchField.setPromptText("Tìm theo tiêu đề, quận, địa chỉ...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        ComboBox<String> districtFilter = new ComboBox<>();
        districtFilter.getItems().add("Tất cả quận");
        districtFilter.setValue("Tất cả quận");
        districtFilter.setPrefWidth(180);

        CheckBox onlyAvailable = new CheckBox("Chỉ phòng còn trống");
        onlyAvailable.setSelected(false);

        Runnable refreshDistricts = () -> {
            List<String> districts = master.stream()
                    .map(Room::getDistrict)
                    .filter(d -> d != null && !d.isBlank())
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());
            String current = districtFilter.getValue();
            districtFilter.getItems().setAll(FXCollections.observableArrayList("Tất cả quận"));
            districtFilter.getItems().addAll(districts);
            if (current != null && districtFilter.getItems().contains(current)) {
                districtFilter.setValue(current);
            } else {
                districtFilter.setValue("Tất cả quận");
            }
        };
        refreshDistricts.run();

        FilteredList<Room> filtered = new FilteredList<>(master);
        Runnable updateFilter =
                () -> filtered.setPredicate(
                        r -> matches(r, searchField.getText(), districtFilter.getValue(), onlyAvailable.isSelected()));
        updateFilter.run();
        searchField.textProperty().addListener((o, a, b) -> updateFilter.run());
        districtFilter.valueProperty().addListener((o, a, b) -> updateFilter.run());
        onlyAvailable.selectedProperty().addListener((o, a, b) -> updateFilter.run());
        master.addListener((ListChangeListener<Room>) c -> updateFilter.run());

        SortedList<Room> sorted = new SortedList<>(filtered);
        TableView<Room> table = new TableView<>(sorted);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Room, String> colId = new TableColumn<>("Mã");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(70);

        TableColumn<Room, String> colTitle = new TableColumn<>("Tiêu đề");
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Room, String> colDistrict = new TableColumn<>("Quận");
        colDistrict.setCellValueFactory(new PropertyValueFactory<>("district"));
        colDistrict.setPrefWidth(100);

        TableColumn<Room, Double> colPrice = new TableColumn<>("Giá / tháng");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setComparator(Comparator.comparingDouble(Double::doubleValue));
        colPrice.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(MONEY_VI.format(price.longValue()) + " ₫");
                }
            }
        });

        TableColumn<Room, Integer> colArea = new TableColumn<>("m²");
        colArea.setCellValueFactory(new PropertyValueFactory<>("area"));
        colArea.setPrefWidth(50);

        TableColumn<Room, Integer> colFloor = new TableColumn<>("Tầng");
        colFloor.setCellValueFactory(new PropertyValueFactory<>("floor"));
        colFloor.setPrefWidth(55);

        TableColumn<Room, Boolean> colAvail = new TableColumn<>("Trống");
        colAvail.setCellValueFactory(new PropertyValueFactory<>("available"));
        colAvail.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) {
                    setText(null);
                } else {
                    setText(v ? "Có" : "Đã thuê");
                }
            }
        });
        colAvail.setPrefWidth(75);

        table.getColumns().setAll(colId, colTitle, colDistrict, colPrice, colArea, colFloor, colAvail);

        TextArea detail = new TextArea();
        detail.setEditable(false);
        detail.setWrapText(true);
        detail.setPromptText("Chọn một phòng để xem mô tả, tiện ích và liên hệ.");
        detail.setPrefRowCount(8);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, room) -> {
            if (room == null) {
                detail.clear();
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(room.getTitle()).append("\n\n");
            sb.append("Địa chỉ: ").append(room.getAddress()).append("\n");
            sb.append("Diện tích: ").append(room.getArea()).append(" m² — Tầng: ").append(room.getFloor()).append("\n\n");
            sb.append("Mô tả:\n").append(room.getDescription()).append("\n\n");
            sb.append("Tiện ích: ").append(String.join(", ", room.getAmenities())).append("\n\n");
            sb.append("Liên hệ: ").append(room.getContact().getPhone());
            if (room.getContact().getZalo() != null && !room.getContact().getZalo().isBlank()) {
                sb.append(" — Zalo: ").append(room.getContact().getZalo());
            }
            detail.setText(sb.toString());
        });

        Button addBtn = new Button("Thêm phòng");
        Button editBtn = new Button("Sửa");
        Button deleteBtn = new Button("Xóa");
        Button saveBtn = new Button("Lưu ra file");
        Button reloadBtn = new Button("Tải lại");

        editBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        addBtn.setOnAction(e -> {
            Room blank = new Room();
            blank.setId("pt-" + String.format("%03d", nextId(master)));
            RoomEditDialog.show(blank, true).ifPresent(r -> {
                if (!idExists(master, r.getId())) {
                    master.add(r);
                    refreshDistricts.run();
                }
            });
        });

        editBtn.setOnAction(e -> {
            Room sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                return;
            }
            RoomEditDialog.show(sel.copy(), false).ifPresent(updated -> {
                sel.applyFrom(updated);
                table.refresh();
                updateFilter.run();
                refreshDistricts.run();
                table.getSelectionModel().clearSelection();
                table.getSelectionModel().select(sel);
            });
        });

        deleteBtn.setOnAction(e -> {
            Room sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                master.remove(sel);
                refreshDistricts.run();
            }
        });

        saveBtn.setOnAction(e -> RoomDataService.getInstance().save());

        reloadBtn.setOnAction(e -> {
            RoomDataService.getInstance().loadData();
            refreshDistricts.run();
            table.refresh();
        });

        HBox toolbar = new HBox(10, searchField, districtFilter, onlyAvailable, addBtn, editBtn, deleteBtn, saveBtn, reloadBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 10, 0));

        VBox top = new VBox(6, title, toolbar);
        root.setTop(top);

        BorderPane center = new BorderPane();
        center.setCenter(table);
        Label detailLabel = new Label("Chi tiết");
        detailLabel.setStyle("-fx-font-weight: bold");
        VBox right = new VBox(6, detailLabel, detail);
        VBox.setVgrow(detail, Priority.ALWAYS);
        right.setPrefWidth(320);
        right.setPadding(new Insets(0, 0, 0, 12));
        center.setRight(right);
        root.setCenter(center);

        Scene scene = new Scene(root, 1100, 640);
        stage.setTitle("Quản lý phòng trọ — JavaFX (dữ liệu JSON như QuanLyTro_ReactJS)");
        stage.setScene(scene);

        districtFilter.setConverter(new StringConverter<>() {
            @Override
            public String toString(String object) {
                return object != null ? object : "";
            }

            @Override
            public String fromString(String string) {
                return string;
            }
        });
    }

    private static boolean idExists(ObservableList<Room> rooms, String id) {
        boolean exists = rooms.stream().anyMatch(r -> id.equals(r.getId()));
        if (exists) {
            javafx.scene.control.Alert a =
                    new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING, "Mã phòng đã tồn tại.");
            a.setHeaderText(null);
            a.showAndWait();
        }
        return exists;
    }

    private static int nextId(ObservableList<Room> rooms) {
        int max = 0;
        for (Room r : rooms) {
            String id = r.getId();
            if (id != null && id.startsWith("pt-")) {
                try {
                    int n = Integer.parseInt(id.substring(3));
                    max = Math.max(max, n);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return max + 1;
    }

    private static boolean matches(Room r, String q, String district, boolean onlyAvail) {
        if (onlyAvail && !r.isAvailable()) {
            return false;
        }
        if (district != null && !district.equals("Tất cả quận")) {
            if (r.getDistrict() == null || !district.equals(r.getDistrict())) {
                return false;
            }
        }
        if (q == null || q.isBlank()) {
            return true;
        }
        String s = q.toLowerCase(Locale.ROOT);
        return contains(r.getTitle(), s) || contains(r.getDistrict(), s) || contains(r.getAddress(), s)
                || contains(r.getDescription(), s);
    }

    private static boolean contains(String field, String needle) {
        return field != null && field.toLowerCase(Locale.ROOT).contains(needle);
    }

    public void show() {
        stage.show();
    }
}

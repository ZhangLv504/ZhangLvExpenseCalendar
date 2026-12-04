import QtQuick
import QtQuick.Controls
import QtQuick.Layouts
import QtQml

ApplicationWindow {
    id: root
    width: 420
    height: 820
    minimumWidth: 320
    minimumHeight: 560
    visible: true
    title: qsTr("掌律记账")

    // 全局配色：冷调背景 + 靛蓝主色，支出珊瑚红、收入青绿，金额语义一眼可辨。
    QtObject {
        id: theme
        readonly property color primary: "#4F6DB5"
        readonly property color primaryDark: "#3A508B"
        readonly property color primaryLight: "#EAF0FF"
        readonly property color expense: "#E4675B"
        readonly property color income: "#1FA37A"
        readonly property color textMain: "#263445"
        readonly property color textSub: "#8291A3"
        readonly property color surface: "#FFFFFF"
        readonly property color canvas: "#F3F6FB"
        readonly property color line: "#E6EBF2"
        readonly property int cardRadius: 14
    }

    palette: Palette {
        accent: theme.primary
        highlight: theme.primary
        highlightedText: "#FFFFFF"
        base: theme.surface
        alternateBase: "#F7F9FC"
        button: theme.surface
        buttonText: theme.textMain
        text: theme.textMain
        placeholderText: theme.textSub
        light: "#FFFFFF"
        mid: theme.line
        dark: theme.line
        window: "transparent"
        windowText: theme.textMain
    }

    background: Rectangle {
        gradient: Gradient {
            GradientStop { position: 0; color: "#F9FBFF" }
            GradientStop { position: 1; color: "#E8EEF8" }
        }
    }

    component AppToolBar: ToolBar {
        implicitHeight: 56
        background: Rectangle {
            gradient: Gradient {
                GradientStop { position: 0; color: theme.primary }
                GradientStop { position: 1; color: theme.primaryDark }
            }
        }
        palette.buttonText: "#FFFFFF"
        palette.text: "#FFFFFF"
    }

    component HeaderLabel: Label {
        Layout.alignment: Qt.AlignVCenter
        verticalAlignment: Text.AlignVCenter
        color: "#FFFFFF"
    }

    component AppHeaderRow: RowLayout {
        anchors.fill: parent
        anchors.leftMargin: 12
        anchors.rightMargin: 12
        spacing: 4
    }

    component HeaderButton: ToolButton {
        id: headerBtn
        palette.buttonText: "#FFFFFF"
        opacity: enabled ? 1 : 0.45
        Layout.alignment: Qt.AlignVCenter
        font.pixelSize: 18
        background: Rectangle {
            radius: 8
            color: headerBtn.down ? "#33FFFFFF" : (headerBtn.hovered ? "#1AFFFFFF" : "transparent")
        }
    }

    component SquareArrowButton: ToolButton {
        id: arrowBtn
        property bool leftArrow: true
        implicitWidth: 36
        implicitHeight: 36
        Layout.preferredWidth: 36
        Layout.preferredHeight: 36
        Layout.alignment: Qt.AlignVCenter
        opacity: enabled ? 1 : 0.45
        background: Rectangle {
            radius: 8
            color: arrowBtn.down ? "#44FFFFFF" : (arrowBtn.hovered ? "#2AFFFFFF" : "#16FFFFFF")
            border.color: "#44FFFFFF"
            border.width: 1
        }
        contentItem: Item {
            Canvas {
                anchors.centerIn: parent
                width: 10
                height: 16
                contextType: "2d"
                antialiasing: true
                property bool pointsLeft: arrowBtn.leftArrow
                onPointsLeftChanged: requestPaint()
                onPaint: {
                    var ctx = getContext("2d");
                    ctx.clearRect(0, 0, width, height);
                    ctx.strokeStyle = "#FFFFFF";
                    ctx.lineWidth = 2;
                    ctx.lineCap = "round";
                    ctx.lineJoin = "round";
                    ctx.beginPath();
                    if (pointsLeft) {
                        ctx.moveTo(width - 2, 1);
                        ctx.lineTo(2, height / 2);
                        ctx.lineTo(width - 2, height - 1);
                    } else {
                        ctx.moveTo(2, 1);
                        ctx.lineTo(width - 2, height / 2);
                        ctx.lineTo(2, height - 1);
                    }
                    ctx.stroke();
                }
            }
        }
    }

    component SquareBack: RowLayout {
        id: backRow
        signal clicked()
        property bool enabled: true
        spacing: 8
        Layout.alignment: Qt.AlignVCenter
        SquareArrowButton {
            leftArrow: true
            enabled: backRow.enabled
            onClicked: backRow.clicked()
        }
        HeaderLabel {
            text: qsTr("返回")
            font.pixelSize: 16
        }
    }

    component PrimaryButton: Button {
        palette.buttonText: "#FFFFFF"
        implicitHeight: 52
        font.pixelSize: 16
        background: Rectangle {
            radius: 10
            gradient: Gradient {
                GradientStop { position: 0; color: "#5A78C4" }
                GradientStop { position: 1; color: "#3A508B" }
            }
        }
    }

    component AppCard: Rectangle {
        color: theme.surface
        radius: theme.cardRadius
        border.color: theme.line
        border.width: 1
    }

    component AppFieldBackground: Rectangle {
        radius: 10
        color: theme.surface
        border.color: theme.line
        border.width: 1
    }

    component AppTextField: TextField {
        id: field
        implicitHeight: 40
        leftPadding: 12
        rightPadding: 12
        font.pixelSize: 14
        color: theme.textMain
        placeholderTextColor: theme.textSub
        selectByMouse: true
        background: Rectangle {
            radius: 10
            color: "#FFFFFF"
            border.color: field.activeFocus ? theme.primary : theme.line
            border.width: field.activeFocus ? 2 : 1
        }
    }

    component AppComboBox: ComboBox {
        id: box
        implicitHeight: 40
        leftPadding: 12
        rightPadding: 30
        font.pixelSize: 14
        indicator: Item {
            implicitWidth: 12
            implicitHeight: 8
            x: box.width - width - box.rightPadding + 8
            y: (box.height - height) / 2
            Canvas {
                anchors.fill: parent
                contextType: "2d"
                onPaint: {
                    var ctx = getContext("2d");
                    ctx.clearRect(0, 0, width, height);
                    ctx.fillStyle = theme.primary;
                    ctx.beginPath();
                    ctx.moveTo(0, 1);
                    ctx.lineTo(width, 1);
                    ctx.lineTo(width / 2, height - 1);
                    ctx.closePath();
                    ctx.fill();
                }
            }
        }
        background: Rectangle {
            radius: 10
            color: theme.surface
            border.color: box.activeFocus || box.popup.visible ? theme.primary : theme.line
            border.width: box.activeFocus || box.popup.visible ? 2 : 1
            Behavior on border.color { ColorAnimation { duration: 120 } }
        }
        popup: Popup {
            y: box.height + 2
            width: box.width
            implicitHeight: Math.min(contentItem.implicitHeight + 12, 260)
            padding: 6
            contentItem: ListView {
                id: popupList
                clip: true
                model: box.model
                implicitHeight: contentHeight
                delegate: ItemDelegate {
                    width: popupList.width
                    height: 36
                    highlighted: box.highlightedIndex === index
                    onClicked: {
                        box.currentIndex = index
                        box.activated(index)
                        box.popup.close()
                    }
                    contentItem: Label {
                        text: modelData
                        color: highlighted ? theme.primary : theme.textMain
                        font.pixelSize: 14
                        verticalAlignment: Text.AlignVCenter
                        leftPadding: 10
                    }
                    background: Rectangle {
                        radius: 6
                        color: parent.highlighted ? theme.primaryLight : "transparent"
                    }
                }
            }
            background: Rectangle {
                radius: 10
                color: theme.surface
                border.color: theme.line
                border.width: 1
            }
        }
    }

    component AppRadioButton: RadioButton {
        id: radio
        implicitHeight: 34
        spacing: 10
        indicator: Rectangle {
            x: radio.leftPadding
            y: radio.height / 2 - height / 2
            width: 18
            height: 18
            radius: 9
            color: theme.surface
            border.color: radio.checked ? theme.primary : theme.line
            border.width: radio.checked ? 5 : 2
            Behavior on border.color { ColorAnimation { duration: 120 } }
        }
        contentItem: Label {
            text: radio.text
            color: radio.checked ? theme.primary : theme.textMain
            font.pixelSize: 14
            font.bold: radio.checked
            verticalAlignment: Text.AlignVCenter
            leftPadding: radio.indicator.width + radio.spacing
        }
    }

    component SecondaryButton: Button {
        id: btn
        implicitHeight: 38
        leftPadding: 14
        rightPadding: 14
        font.pixelSize: 14
        palette.buttonText: theme.primary
        background: Rectangle {
            radius: 10
            color: btn.down ? theme.primaryLight : theme.surface
            border.color: btn.activeFocus ? theme.primary : theme.line
            border.width: 1
        }
    }

    component LinkButton: ToolButton {
        palette.buttonText: theme.primary
        background: Rectangle { color: "transparent" }
        font.pixelSize: 13
    }

    component AppListItem: ItemDelegate {
        width: ListView.view.width
        background: Rectangle {
            color: parent.highlighted || parent.pressed ? theme.primaryLight : "transparent"
        }
    }

    component AppTumbler: Tumbler {
        delegate: ItemDelegate {
            width: parent.width
            height: 30
            highlighted: Tumbler.highlightedIndex === index
            contentItem: Label {
                text: modelData
                color: highlighted ? theme.primary : theme.textSub
                font.pixelSize: highlighted ? 16 : 14
                font.bold: highlighted
                horizontalAlignment: Text.AlignHCenter
                verticalAlignment: Text.AlignVCenter
            }
            background: Rectangle {
                radius: 8
                color: parent.highlighted ? theme.primaryLight : "transparent"
            }
        }
    }

    component TrendChartCard: AppCard {
        id: trendCard
        property int chartType: 0
        property var points: []
        property string selectionText: ""

        Layout.fillWidth: true
        Layout.preferredHeight: 240
        implicitHeight: 240

        onPointsChanged: trendCanvas.requestPaint()
        onChartTypeChanged: trendCanvas.requestPaint()

        ColumnLayout {
            anchors.fill: parent
            anchors.margins: 10
            spacing: 6

            RowLayout {
                Layout.fillWidth: true
                Label {
                    text: chartType === 0 ? qsTr("近6个月支出总额") : qsTr("近6个月收入总额")
                    font.pixelSize: 14
                    font.bold: true
                }
                Item { Layout.fillWidth: true }
                Label {
                    text: selectionText
                    color: chartType === 1 ? theme.income : theme.expense
                    font.pixelSize: 12
                    font.bold: true
                }
            }

            Canvas {
                id: trendCanvas
                Layout.fillWidth: true
                Layout.preferredHeight: 190
                height: 190
                contextType: "2d"
                antialiasing: true

                property real padLeft: 16
                property real padRight: 16
                property real padTop: 14
                property real padBottom: 28
                property color lineColor: chartType === 1 ? theme.income : theme.expense

                onPaint: {
                    var ctx = getContext("2d");
                    ctx.clearRect(0, 0, width, height);
                    var plotW = width - padLeft - padRight;
                    var plotH = height - padTop - padBottom;

                    ctx.strokeStyle = theme.line;
                    ctx.lineWidth = 1;
                    for (var g = 0; g <= 3; ++g) {
                        var gy = padTop + plotH * g / 3;
                        ctx.beginPath();
                        ctx.moveTo(padLeft, gy);
                        ctx.lineTo(width - padRight, gy);
                        ctx.stroke();
                    }

                    var pts = trendCard.points;
                    if (!pts || pts.length === 0) {
                        ctx.fillStyle = theme.textSub;
                        ctx.font = "12px sans-serif";
                        ctx.textAlign = "center";
                        ctx.fillText(qsTr("暂无趋势数据"), width / 2, height / 2);
                        return;
                    }

                    var maxCents = 1;
                    for (var m = 0; m < pts.length; ++m) {
                        if (pts[m].cents > maxCents) maxCents = pts[m].cents;
                    }
                    maxCents = maxCents * 1.2;

                    var xs = [], ys = [];
                    for (var i = 0; i < pts.length; ++i) {
                        xs.push(pts.length === 1 ? padLeft + plotW / 2
                                                  : padLeft + plotW * i / (pts.length - 1));
                        ys.push(padTop + plotH * (1 - pts[i].cents / maxCents));
                    }

                    var gradient = ctx.createLinearGradient(0, padTop, 0, padTop + plotH);
                    gradient.addColorStop(0, chartType === 1
                        ? "rgba(31,163,122,0.20)" : "rgba(228,103,91,0.20)");
                    gradient.addColorStop(1, "rgba(255,255,255,0)");
                    ctx.beginPath();
                    ctx.moveTo(xs[0], padTop + plotH);
                    for (var a = 0; a < xs.length; ++a) ctx.lineTo(xs[a], ys[a]);
                    ctx.lineTo(xs[xs.length - 1], padTop + plotH);
                    ctx.closePath();
                    ctx.fillStyle = gradient;
                    ctx.fill();

                    ctx.beginPath();
                    ctx.moveTo(xs[0], ys[0]);
                    for (var b = 1; b < xs.length; ++b) ctx.lineTo(xs[b], ys[b]);
                    ctx.strokeStyle = lineColor;
                    ctx.lineWidth = 2.5;
                    ctx.stroke();

                    for (var k = 0; k < xs.length; ++k) {
                        ctx.beginPath();
                        ctx.arc(xs[k], ys[k], 3.5, 0, Math.PI * 2);
                        ctx.fillStyle = "#FFFFFF";
                        ctx.fill();
                        ctx.strokeStyle = lineColor;
                        ctx.lineWidth = 2;
                        ctx.stroke();
                        ctx.textAlign = "center";
                        ctx.fillStyle = theme.textSub;
                        ctx.font = "10px sans-serif";
                        ctx.fillText(pts[k].label, xs[k], height - 8);
                        ctx.fillStyle = lineColor;
                        ctx.font = "bold 9px sans-serif";
                        ctx.fillText(pts[k].text, xs[k], Math.max(11, ys[k] - 8));
                    }
                }

                MouseArea {
                    anchors.fill: parent
                    onClicked: {
                        var pts = trendCard.points;
                        if (!pts || pts.length === 0) return;
                        var plotW = trendCanvas.width - trendCanvas.padLeft - trendCanvas.padRight;
                        var ratio = (mouse.x - trendCanvas.padLeft) / plotW;
                        var idx = Math.round(ratio * (pts.length - 1));
                        if (idx < 0) idx = 0;
                        if (idx >= pts.length) idx = pts.length - 1;
                        trendCard.selectionText = pts[idx].year + qsTr("年") + pts[idx].label
                            + "  " + pts[idx].text;
                    }
                }
            }
        }
    }

    component DailyExpenseChartCard: AppCard {
        id: dailyCard
        property var points: []
        property string selectionText: ""

        Layout.fillWidth: true
        Layout.preferredHeight: 240
        implicitHeight: 240

        onPointsChanged: dailyCanvas.requestPaint()

        ColumnLayout {
            anchors.fill: parent
            anchors.margins: 10
            spacing: 6

            RowLayout {
                Layout.fillWidth: true
                Label {
                    text: qsTr("当月每天消费")
                    font.pixelSize: 14
                    font.bold: true
                }
                Item { Layout.fillWidth: true }
                Label {
                    text: selectionText
                    color: theme.expense
                    font.pixelSize: 12
                    font.bold: true
                }
            }

            Canvas {
                id: dailyCanvas
                Layout.fillWidth: true
                Layout.preferredHeight: 190
                height: 190
                contextType: "2d"
                antialiasing: true

                property real padLeft: 12
                property real padRight: 12
                property real padTop: 14
                property real padBottom: 28

                onPaint: {
                    var ctx = getContext("2d");
                    ctx.clearRect(0, 0, width, height);
                    var plotW = width - padLeft - padRight;
                    var plotH = height - padTop - padBottom;

                    ctx.strokeStyle = theme.line;
                    ctx.lineWidth = 1;
                    for (var g = 0; g <= 3; ++g) {
                        var gy = padTop + plotH * g / 3;
                        ctx.beginPath();
                        ctx.moveTo(padLeft, gy);
                        ctx.lineTo(width - padRight, gy);
                        ctx.stroke();
                    }

                    var pts = dailyCard.points;
                    if (!pts || pts.length === 0) {
                        ctx.fillStyle = theme.textSub;
                        ctx.font = "12px sans-serif";
                        ctx.textAlign = "center";
                        ctx.fillText(qsTr("暂无每日消费数据"), width / 2, height / 2);
                        return;
                    }

                    var maxCents = 1;
                    for (var m = 0; m < pts.length; ++m) {
                        if (pts[m].cents > maxCents) maxCents = pts[m].cents;
                    }
                    maxCents = maxCents * 1.2;

                    var slotW = plotW / pts.length;
                    var barW = Math.max(3, Math.min(12, slotW * 0.62));
                    for (var i = 0; i < pts.length; ++i) {
                        var h = plotH * pts[i].cents / maxCents;
                        var x = padLeft + slotW * i + (slotW - barW) / 2;
                        var y = padTop + plotH - h;
                        ctx.fillStyle = pts[i].cents > 0 ? theme.expense : theme.line;
                        ctx.fillRect(x, y, barW, h > 0 ? h : 1);

                        ctx.textAlign = "center";
                        ctx.fillStyle = theme.textSub;
                        ctx.font = "9px sans-serif";
                        if (i % 5 === 0 || i === pts.length - 1)
                            ctx.fillText(pts[i].label, x + barW / 2, height - 8);
                    }
                }

                MouseArea {
                    anchors.fill: parent
                    onClicked: {
                        var pts = dailyCard.points;
                        if (!pts || pts.length === 0) return;
                        var plotW = dailyCanvas.width - dailyCanvas.padLeft - dailyCanvas.padRight;
                        var slotW = plotW / pts.length;
                        var idx = Math.floor((mouse.x - dailyCanvas.padLeft) / slotW);
                        if (idx < 0) idx = 0;
                        if (idx >= pts.length) idx = pts.length - 1;
                        dailyCard.selectionText = pts[idx].label + "  " + pts[idx].text;
                    }
                }
            }
        }
    }

    component CategoryPieCard: AppCard {
        id: pieCard
        property int chartType: 0
        property var slices: []
        property string totalText: ""

        Layout.fillWidth: true
        Layout.preferredHeight: 340
        implicitHeight: 340

        onSlicesChanged: pieCanvas.requestPaint()
        onChartTypeChanged: pieCanvas.requestPaint()

        ColumnLayout {
            anchors.fill: parent
            anchors.margins: 10
            spacing: 6

            RowLayout {
                Layout.fillWidth: true
                Label {
                    text: chartType === 0 ? qsTr("消费分类占比") : qsTr("收入分类占比")
                    font.pixelSize: 14
                    font.bold: true
                }
                Item { Layout.fillWidth: true }
                Label {
                    text: qsTr("合计 ") + totalText
                    color: theme.textSub
                    font.pixelSize: 12
                }
            }

            Canvas {
                id: pieCanvas
                Layout.fillWidth: true
                Layout.preferredHeight: 170
                height: 170
                contextType: "2d"
                antialiasing: true

                onPaint: {
                    var ctx = getContext("2d");
                    ctx.clearRect(0, 0, width, height);
                    var cx = width / 2;
                    var cy = height / 2;
                    var r = Math.min(width * 0.38, height * 0.44);
                    var inner = r * 0.58;
                    var data = pieCard.slices;
                    var total = 0;
                    for (var i = 0; i < data.length; ++i) total += data[i].cents;

                    if (total <= 0) {
                        ctx.strokeStyle = theme.line;
                        ctx.lineWidth = r - inner;
                        ctx.beginPath();
                        ctx.arc(cx, cy, (r + inner) / 2, 0, Math.PI * 2);
                        ctx.stroke();
                        ctx.fillStyle = theme.textSub;
                        ctx.font = "12px sans-serif";
                        ctx.textAlign = "center";
                        ctx.fillText(qsTr("本月暂无分类数据"), cx, cy + 4);
                        return;
                    }

                    var start = -Math.PI / 2;
                    for (var j = 0; j < data.length; ++j) {
                        var sweep = data[j].cents / total * Math.PI * 2;
                        ctx.beginPath();
                        ctx.arc(cx, cy, r, start, start + sweep);
                        ctx.arc(cx, cy, inner, start + sweep, start, true);
                        ctx.closePath();
                        ctx.fillStyle = data[j].color;
                        ctx.fill();
                        ctx.strokeStyle = "#FFFFFF";
                        ctx.lineWidth = 1.5;
                        ctx.stroke();
                        start += sweep;
                    }

                    ctx.textAlign = "center";
                    ctx.fillStyle = theme.textMain;
                    ctx.font = "11px sans-serif";
                    ctx.fillText(qsTr("合计"), cx, cy - 6);
                    ctx.fillStyle = chartType === 1 ? theme.income : theme.expense;
                    ctx.font = "bold 14px sans-serif";
                    ctx.fillText(totalText, cx, cy + 12);
                }
            }

            GridLayout {
                Layout.fillWidth: true
                Layout.alignment: Qt.AlignTop
                Layout.topMargin: 4
                columns: width > 340 ? 2 : 1
                rowSpacing: 4
                columnSpacing: 12
                Repeater {
                    model: pieCard.slices
                    RowLayout {
                        Layout.fillWidth: true
                        spacing: 4
                        Rectangle {
                            Layout.preferredWidth: 10
                            Layout.preferredHeight: 10
                            radius: 3
                            color: modelData.color
                        }
                        Label {
                            Layout.fillWidth: true
                            text: modelData.category
                            font.pixelSize: 11
                            elide: Text.ElideRight
                        }
                        Label {
                            text: modelData.percent + "%"
                            color: theme.textSub
                            font.pixelSize: 10
                        }
                        Label {
                            text: modelData.amountText
                            font.pixelSize: 11
                            font.bold: true
                        }
                    }
                }
            }
        }
    }

    StackView {
        id: stack
        anchors.fill: parent
        initialItem: listPage
    }

    // 全局轻提示（导出结果等），避免 Popup/Dialog 在模拟器的渲染问题
    Label {
        id: toast
        anchors.horizontalCenter: parent.horizontalCenter
        anchors.bottom: parent.bottom
        anchors.bottomMargin: 96
        z: 100
        visible: false
        padding: 10
        color: "#FFFFFF"
        font.pixelSize: 13
        background: Rectangle { color: "#263445"; radius: 10 }
    }
    Timer {
        id: toastTimer
        interval: 2600
        onTriggered: toast.visible = false
    }
    Connections {
        target: app
        function onExportFinished(ok, message) {
            toast.text = message;
            toast.color = ok ? "#FFFFFF" : "#FFFFFF";
            toast.visible = true;
            toastTimer.restart();
        }
    }

    Component {
        id: listPage
        Page {
            background: Rectangle { color: "transparent" }
            property var dailyMap: ({})

            function reloadDailyMap() { dailyMap = app.monthDailyMap() }

            header: AppToolBar {
                AppHeaderRow {
                    SquareArrowButton {
                        leftArrow: true
                        enabled: app.currentMonth > 1 || app.currentYear > 2000
                        onClicked: {
                            var y = app.currentYear;
                            var m = app.currentMonth - 1;
                            if (m < 1) { m = 12; y -= 1; }
                            app.currentYear = y;
                            app.currentMonth = m;
                        }
                    }
                    HeaderLabel {
                        Layout.fillWidth: true
                        horizontalAlignment: Qt.AlignHCenter
                        // 两行显示（年份在上、月份在下），单行在窄屏会挤压两侧箭头按钮
                        text: app.currentYear + qsTr("年") + "\n" + app.currentMonth + qsTr("月")
                        font.pixelSize: 13
                        font.bold: true
                    }
                    SquareArrowButton {
                        leftArrow: false
                        enabled: app.canGoNextMonth
                        onClicked: {
                            if (!app.canGoNextMonth) return;
                            var y = app.currentYear;
                            var m = app.currentMonth + 1;
                            if (m > 12) { m = 1; y += 1; }
                            app.currentYear = y;
                            app.currentMonth = m;
                        }
                    }
                    HeaderButton {
                        text: qsTr("日历")
                        onClicked: stack.push(calendarPage)
                    }
                    HeaderButton {
                        text: qsTr("导出")
                        onClicked: app.exportMonthCsv(app.currentYear, app.currentMonth)
                    }
                    HeaderButton {
                        text: qsTr("备份")
                        onClicked: stack.push(backupPage)
                    }
                    HeaderButton {
                        text: qsTr("分类")
                        onClicked: stack.push(categoryPage)
                    }
                }
            }

            ColumnLayout {
                anchors.fill: parent
                anchors.margins: 12
                spacing: 10

                Rectangle {
                    Layout.fillWidth: true
                    Layout.preferredHeight: 112
                    radius: 16
                    clip: true
                    gradient: Gradient {
                        GradientStop { position: 0; color: "#5A78C4" }
                        GradientStop { position: 1; color: "#3A508B" }
                    }
                    Rectangle {
                        width: 150
                        height: 150
                        radius: 75
                        color: "#22FFFFFF"
                        anchors.right: parent.right
                        anchors.rightMargin: -40
                        anchors.top: parent.top
                        anchors.topMargin: -70
                    }
                    RowLayout {
                        anchors.fill: parent
                        anchors.margins: 16
                        spacing: 12
                        ColumnLayout {
                            Layout.fillWidth: true
                            spacing: 4
                            Label { text: qsTr("本月收入"); color: "#D7E3FF"; font.pixelSize: 12 }
                            Label { text: app.monthIncomeText; color: "#FFFFFF"; font.pixelSize: 22; font.bold: true }
                        }
                        Rectangle { width: 1; height: 46; color: "#55FFFFFF" }
                        ColumnLayout {
                            Layout.fillWidth: true
                            spacing: 4
                            Label { text: qsTr("本月支出"); color: "#FFD9D4"; font.pixelSize: 12 }
                            Label { text: app.monthExpenseText; color: "#FFFFFF"; font.pixelSize: 22; font.bold: true }
                        }
                    }
                }

                RowLayout {
                    Layout.fillWidth: true
                    spacing: 8
                    AppComboBox {
                        id: typeFilter
                        Layout.preferredWidth: 104
                        model: [qsTr("全部"), qsTr("支出"), qsTr("收入")]
                        onActivated: app.filterType = currentIndex - 1
                    }
                    AppTextField {
                        id: searchField
                        Layout.fillWidth: true
                        placeholderText: qsTr("搜索分类或备注")
                        // 防抖：连续输入时不在每个字符都重置模型，避免列表闪烁。
                        onTextChanged: {
                            if (searchField.text === app.searchKeyword) return;
                            searchDebounce.restart();
                        }
                    }
                }
                Timer {
                    id: searchDebounce
                    interval: 260
                    onTriggered: app.searchKeyword = searchField.text
                }
                Connections {
                    target: app
                    function onFilterChanged() {
                        typeFilter.currentIndex = app.filterType + 1
                        if (searchField.text !== app.searchKeyword)
                            searchField.text = app.searchKeyword
                    }
                    function onMonthChanged() { reloadDailyMap() }
                    function onSummaryChanged() { reloadDailyMap() }
                }
                Component.onCompleted: reloadDailyMap()

                RowLayout {
                    Layout.fillWidth: true
                    Label {
                        Layout.fillWidth: true
                        text: qsTr("明细")
                        font.pixelSize: 14
                        font.bold: true
                        color: theme.textMain
                    }
                    LinkButton {
                        text: qsTr("分类统计 ›")
                        onClicked: stack.push(statsPage)
                    }
                    LinkButton {
                        text: qsTr("图表 ›")
                        onClicked: stack.push(chartsPage)
                    }
                }

                Item {
                    Layout.fillWidth: true
                    Layout.fillHeight: true
                    ListView {
                        id: transactionList
                        anchors.fill: parent
                        clip: true
                        model: app.model
                        section.property: "dayText"
                        section.criteria: ViewSection.FullString
                        section.labelPositioning: ViewSection.InlineLabels | ViewSection.CurrentLabelAtStart
                        section.delegate: Rectangle {
                            width: ListView.view.width
                            height: 34
                            color: theme.canvas

                            function sectionParts() {
                                var parts = String(section).split("-");
                                return { year: Number(parts[0]), month: Number(parts[1]), day: Number(parts[2]) };
                            }
                            function dayInfo() {
                                var p = sectionParts();
                                return dailyMap[String(p.day)] || {};
                            }

                            RowLayout {
                                anchors.fill: parent
                                anchors.leftMargin: 10
                                anchors.rightMargin: 10
                                Label {
                                    Layout.fillWidth: true
                                    text: {
                                        var p = sectionParts();
                                        var weekday = ["日", "一", "二", "三", "四", "五", "六"][
                                            new Date(p.year, p.month - 1, p.day).getDay()];
                                        return p.month + qsTr("月") + p.day + qsTr("日 周") + weekday;
                                    }
                                    color: theme.textMain
                                    font.pixelSize: 12
                                    font.bold: true
                                }
                                Label {
                                    color: theme.income
                                    font.pixelSize: 11
                                    text: dayInfo().incomeText ? qsTr("收 ") + dayInfo().incomeText : ""
                                }
                                Label {
                                    color: theme.expense
                                    font.pixelSize: 11
                                    text: dayInfo().expenseText ? qsTr("支 ") + dayInfo().expenseText : ""
                                }
                            }
                        }
                        delegate: Item {
                            width: ListView.view.width
                            height: 72
                            Rectangle {
                                anchors.fill: parent
                                anchors.topMargin: 2
                                anchors.bottomMargin: 2
                                radius: 12
                                color: theme.surface
                                border.color: theme.line
                                border.width: 1
                            }
                            // 纯 anchors 布局：嵌套 ColumnLayout 的 Layout.fillWidth 在
                            // Qt 6.8 部分平台不生效（列宽被限制为 implicitWidth），会
                            // 导致金额列贴内容而非贴行右缘，故此处不用 RowLayout。
                            Item {
                                id: txRow
                                anchors.fill: parent
                                anchors.margins: 10
                                Rectangle {
                                    id: txBadge
                                    width: 38
                                    height: 38
                                    radius: 19
                                    anchors.verticalCenter: parent.verticalCenter
                                    color: model.txType === 1 ? "#E4F5EE" : "#FDEDEB"
                                    Label {
                                        anchors.centerIn: parent
                                        text: model.txType === 1 ? "+" : "−"
                                        color: model.txType === 1 ? theme.income : theme.expense
                                        font.pixelSize: 20
                                        font.bold: true
                                    }
                                }
                                Label {
                                    id: amountLabel
                                    width: 104
                                    anchors.right: parent.right
                                    anchors.verticalCenter: parent.verticalCenter
                                    horizontalAlignment: Text.AlignRight
                                    text: (model.txType === 1 ? "+" : "-") + model.amountText
                                    color: model.txType === 1 ? theme.income : theme.expense
                                    font.pixelSize: 16
                                    font.bold: true
                                }
                                Column {
                                    anchors.left: txBadge.right
                                    anchors.leftMargin: 10
                                    anchors.right: amountLabel.left
                                    anchors.rightMargin: 10
                                    anchors.verticalCenter: parent.verticalCenter
                                    spacing: 2
                                    Label {
                                        width: parent.width
                                        text: model.category
                                        font.pixelSize: 15
                                        font.bold: true
                                        color: theme.textMain
                                        elide: Text.ElideRight
                                    }
                                    Label {
                                        width: parent.width
                                        text: model.note ? model.note : qsTr(" ")
                                        font.pixelSize: 11
                                        color: theme.textSub
                                        elide: Text.ElideRight
                                    }
                                }
                            }
                            MouseArea {
                                anchors.fill: parent
                                onClicked: stack.push(editPage, { isNew: false, row: model.index })
                            }
                        }
                    }
                    Label {
                        anchors.centerIn: parent
                        visible: app.model.count === 0
                        text: app.filterActive ? qsTr("没有符合条件的账目") : qsTr("本月还没有账目")
                        color: theme.textSub
                    }
                }
            }

            Button {
                anchors.right: parent.right
                anchors.bottom: parent.bottom
                anchors.margins: 20
                width: 124
                height: 50
                text: qsTr("+ 记一笔")
                palette.buttonText: "#FFFFFF"
                background: Rectangle {
                    radius: 25
                    gradient: Gradient {
                        GradientStop { position: 0; color: "#5A78C4" }
                        GradientStop { position: 1; color: "#3A508B" }
                    }
                }
                onClicked: stack.push(editPage, { isNew: true, row: -1 })
            }
        }
    }

    // 记一笔 / 编辑页
    Component {
        id: editPage
        Page {
            // 不透明背景：软键盘 adjustResize 时减少透明层重绘导致的一闪
            background: Rectangle { color: theme.canvas }
            property bool isNew: true
            property int row: -1
            property int selectedType: 0
            property bool datePickerExpanded: false

            // 日期选择器：只选年月日，不输入时分；年份上限为今年，当月上限为今天
            readonly property var yearModel: (function() {
                var arr = [];
                for (var y = 2000; y <= new Date().getFullYear(); ++y) arr.push(y);
                return arr;
            })()
            readonly property var monthModel: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12]
            readonly property int pickerYear: yearModel[yearTumbler.currentIndex] || 2000
            readonly property int pickerMonth: monthModel[monthTumbler.currentIndex] || 1
            property int selectedDay: 1

            function two(n) { return (n < 10 ? "0" : "") + n; }

            function maxDayOf(y, m) {
                var dim = new Date(y, m, 0).getDate();
                var today = new Date();
                if (y === today.getFullYear() && m === today.getMonth() + 1)
                    dim = Math.min(dim, today.getDate());
                return dim;
            }

            function rebuildDays() {
                var max = maxDayOf(pickerYear, pickerMonth);
                var arr = [];
                for (var d = 1; d <= max; ++d) arr.push(d);
                dayTumbler.model = arr;
                if (dayTumbler.currentIndex < 0) dayTumbler.currentIndex = 0;
                if (dayTumbler.currentIndex >= max) dayTumbler.currentIndex = max - 1;
                selectedDay = dayTumbler.currentIndex + 1;
            }

            function pickedDateText() {
                return pickerYear + "-" + two(pickerMonth) + "-" + two(selectedDay);
            }

            function applyType(t) {
                selectedType = t;
                incomeRadio.checked = (t === 1);
                expenseRadio.checked = (t === 0);
                categoryCombo.model = (t === 1) ? app.incomeCategories() : app.expenseCategories();
                categoryCombo.currentIndex = 0;
            }

            Component.onCompleted: {
                var y, m, d;
                if (!isNew) {
                    var rec = app.recordAt(row);
                    amountField.text = rec.amountText;
                    noteField.text = rec.note;
                    var parts = String(rec.dateText).split("-");
                    y = Number(parts[0]);
                    m = Number(parts[1]);
                    d = Number(parts[2]);
                    applyType(rec.type);
                    var cats = (rec.type === 1) ? app.incomeCategories() : app.expenseCategories();
                    categoryCombo.currentIndex = cats.indexOf(rec.category);
                } else {
                    var today = new Date();
                    y = today.getFullYear();
                    m = today.getMonth() + 1;
                    d = today.getDate();
                    applyType(0);
                }
                if (!y) y = new Date().getFullYear();
                if (!m || m < 1 || m > 12) m = 1;
                yearTumbler.currentIndex = Math.max(0, y - 2000);
                monthTumbler.currentIndex = m - 1;
                rebuildDays();
                dayTumbler.currentIndex = Math.max(0, Math.min(d - 1, maxDayOf(y, m) - 1));
                selectedDay = dayTumbler.currentIndex + 1;
                errorLabel.text = "";
            }

            header: AppToolBar {
                AppHeaderRow {
                    SquareBack {
                        onClicked: stack.pop()
                    }
                    HeaderLabel {
                        Layout.fillWidth: true
                        horizontalAlignment: Qt.AlignHCenter
                        text: isNew ? qsTr("记一笔") : qsTr("编辑账目")
                        font.pixelSize: 18
                        font.bold: true
                    }
                }
            }

            // 字段区可滚动，红色错误提示与保存栏固定在底部：
            // 软键盘弹出（adjustResize）时窗口变矮，保存按钮始终可见可点。
            ColumnLayout {
                anchors.fill: parent
                anchors.margins: 16
                spacing: 10

                Flickable {
                    id: formFlick
                    Layout.fillWidth: true
                    Layout.fillHeight: true
                    clip: true
                    contentWidth: width
                    contentHeight: formColumn.implicitHeight
                    boundsBehavior: Flickable.StopAtBounds

                    ColumnLayout {
                        id: formColumn
                        width: formFlick.width
                        spacing: 12

                        RowLayout {
                            Layout.fillWidth: true
                            ButtonGroup { id: typeGroup }
                            AppRadioButton {
                                id: expenseRadio
                                text: qsTr("支出")
                                ButtonGroup.group: typeGroup
                                onCheckedChanged: if (checked) applyType(0)
                            }
                            AppRadioButton {
                                id: incomeRadio
                                text: qsTr("收入")
                                ButtonGroup.group: typeGroup
                                onCheckedChanged: if (checked) applyType(1)
                            }
                        }

                        Label { text: qsTr("分类"); color: theme.textSub; font.pixelSize: 13 }
                        AppComboBox {
                            id: categoryCombo
                            Layout.fillWidth: true
                            model: app.expenseCategories()
                        }

                        Label { text: qsTr("金额"); color: theme.textSub; font.pixelSize: 13 }
                        AppTextField {
                            id: amountField
                            Layout.fillWidth: true
                            placeholderText: qsTr("如 12.34")
                            inputMethodHints: Qt.ImhFormattedNumbersOnly
                        }

                        Label {
                            text: qsTr("日期")
                            color: theme.textSub
                            font.pixelSize: 13
                            Layout.topMargin: 12
                        }
                        // 默认只显示所选日期；点击展开滚轮选择器，再点收起
                        SecondaryButton {
                            id: dateDisplay
                            Layout.fillWidth: true
                            Layout.preferredHeight: 40
                            // 直接内联表达式，随滚轮选择自动刷新
                            text: pickerYear + "-" + two(pickerMonth) + "-" + two(selectedDay)
                            onClicked: datePickerExpanded = !datePickerExpanded
                        }
                        RowLayout {
                            visible: datePickerExpanded
                            Layout.fillWidth: true
                            Layout.preferredHeight: datePickerExpanded ? 150 : 0
                            spacing: 2
                            AppTumbler {
                                id: yearTumbler
                                Layout.fillWidth: true
                                Layout.preferredWidth: 120
                                Layout.fillHeight: true
                                model: yearModel
                                visibleItemCount: 5
                                wrap: false
                                font.pixelSize: 16
                                onCurrentIndexChanged: rebuildDays()
                            }
                            Label { text: qsTr("年"); color: theme.textSub; font.pixelSize: 12 }
                            AppTumbler {
                                id: monthTumbler
                                Layout.preferredWidth: 56
                                Layout.fillHeight: true
                                model: monthModel
                                visibleItemCount: 5
                                wrap: false
                                font.pixelSize: 16
                                onCurrentIndexChanged: rebuildDays()
                            }
                            Label { text: qsTr("月"); color: theme.textSub; font.pixelSize: 12 }
                            AppTumbler {
                                id: dayTumbler
                                Layout.preferredWidth: 56
                                Layout.fillHeight: true
                                visibleItemCount: 5
                                wrap: false
                                font.pixelSize: 16
                                onCurrentIndexChanged: selectedDay = currentIndex + 1
                            }
                            Label { text: qsTr("日"); color: theme.textSub; font.pixelSize: 12 }
                        }

                        Label { text: qsTr("备注"); color: theme.textSub; font.pixelSize: 13 }
                        AppTextField {
                            id: noteField
                            Layout.fillWidth: true
                            placeholderText: qsTr("可选")
                        }

                        Item { implicitHeight: 4 }
                    }
                }

                Label {
                    id: errorLabel
                    Layout.fillWidth: true
                    color: theme.expense
                    font.pixelSize: 12
                    wrapMode: Text.Wrap
                    visible: text.length > 0
                }

                RowLayout {
                    Layout.fillWidth: true
                    Layout.topMargin: 2
                    SecondaryButton {
                        visible: !isNew
                        text: qsTr("删除")
                        onClicked: stack.push(confirmDeletePage, { row: row })
                    }
                    PrimaryButton {
                        Layout.fillWidth: true
                        text: qsTr("保存")
                        onClicked: {
                            var cat = categoryCombo.currentText;
                            var dateText = pickedDateText();
                            var msg = isNew
                                ? app.addRecord(selectedType, amountField.text, cat, noteField.text, dateText)
                                : app.updateRecord(row, selectedType, amountField.text, cat, noteField.text, dateText);
                            if (msg) errorLabel.text = msg;
                            else stack.pop();
                        }
                    }
                }
            }
        }
    }

    // 完整备份与恢复页：切换签名/换机前导出账目+分类+预算
    Component {
        id: backupPage
        Page {
            background: Rectangle { color: "transparent" }
            header: AppToolBar {
                AppHeaderRow {
                    SquareBack {
                        onClicked: stack.pop()
                    }
                    HeaderLabel {
                        Layout.fillWidth: true
                        horizontalAlignment: Qt.AlignHCenter
                        text: qsTr("完整备份")
                        font.pixelSize: 18
                        font.bold: true
                    }
                }
            }
            ColumnLayout {
                anchors.fill: parent
                anchors.margins: 16
                spacing: 14

                Label {
                    Layout.fillWidth: true
                    text: qsTr("备份包含全部账目、自定义分类与月度预算，可跨版本、跨签名恢复。")
                    color: "#666"
                    font.pixelSize: 13
                    wrapMode: Text.Wrap
                }
                SecondaryButton {
                    Layout.fillWidth: true
                    text: qsTr("导出完整备份")
                    onClicked: app.exportFullBackup()
                }
                SecondaryButton {
                    Layout.fillWidth: true
                    text: qsTr("从备份恢复")
                    onClicked: stack.push(confirmRestorePage)
                }
                Label {
                    Layout.fillWidth: true
                    text: qsTr("提示：恢复会清空当前账本并整体替换。升级安装新签名版本前，请先导出备份。")
                    color: theme.expense
                    font.pixelSize: 12
                    wrapMode: Text.Wrap
                }
                Item { Layout.fillHeight: true }
            }
        }
    }

    // 恢复确认页
    Component {
        id: confirmRestorePage
        Page {
            background: Rectangle { color: "transparent" }
            header: AppToolBar {
                HeaderLabel {
                    anchors.centerIn: parent
                    text: qsTr("确认恢复")
                    font.pixelSize: 18
                    font.bold: true
                }
            }
            ColumnLayout {
                anchors.centerIn: parent
                spacing: 20
                Label {
                    text: qsTr("恢复将清空当前账本，用备份文件整体替换。此操作不可撤销，确定继续？")
                    font.pixelSize: 15
                    wrapMode: Text.Wrap
                    Layout.preferredWidth: 320
                    horizontalAlignment: Qt.AlignHCenter
                }
                RowLayout {
                    Layout.alignment: Qt.AlignHCenter
                    SecondaryButton { text: qsTr("取消"); onClicked: stack.pop() }
                    PrimaryButton {
                        text: qsTr("选择文件并恢复")
                        onClicked: {
                            var msg = app.importFullBackup();
                            if (!msg) {
                                // 回到明细页（确认页 + 备份页两层）
                                stack.pop();
                                stack.pop();
                            }
                        }
                    }
                }
            }
        }
    }

    // 删除确认页（普通 Page，避开 Dialog 渲染问题）
    Component {
        id: confirmDeletePage
        Page {
            background: Rectangle { color: "transparent" }
            property int row: -1
            header: AppToolBar {
                HeaderLabel {
                    anchors.centerIn: parent
                    text: qsTr("确认删除")
                    font.pixelSize: 18
                    font.bold: true
                }
            }
            ColumnLayout {
                anchors.centerIn: parent
                spacing: 20
                Label {
                    text: qsTr("确定删除这条账目？此操作不可撤销。")
                    font.pixelSize: 15
                }
                RowLayout {
                    Layout.alignment: Qt.AlignHCenter
                    SecondaryButton {
                        text: qsTr("取消")
                        onClicked: stack.pop()
                    }
                    SecondaryButton {
                        text: qsTr("确认删除")
                        onClicked: {
                            var msg = app.deleteRecord(row);
                            if (msg) {
                                errorText.text = msg;
                            } else {
                                // 回退到明细页（编辑页 + 确认页两层）
                                stack.pop();
                                stack.pop();
                            }
                        }
                    }
                }
                Label {
                    id: errorText
                    color: theme.expense
                    font.pixelSize: 12
                    visible: text.length > 0
                }
            }
        }
    }

    // 分类管理页
    Component {
        id: categoryPage
        Page {
            background: Rectangle { color: "transparent" }
            property int editingType: 0

            header: AppToolBar {
                AppHeaderRow {
                    SquareBack {
                        onClicked: stack.pop()
                    }
                    HeaderLabel {
                        Layout.fillWidth: true
                        horizontalAlignment: Qt.AlignHCenter
                        text: qsTr("分类管理")
                        font.pixelSize: 18
                        font.bold: true
                    }
                }
            }

            ColumnLayout {
                id: catLayout
                anchors.fill: parent
                anchors.margins: 12
                spacing: 10

                function reloadCategories() {
                    var details = app.categoryDetails(editingType);
                    catModel.clear();
                    for (var i = 0; i < details.length; ++i) {
                        catModel.append({ name: details[i].name, builtin: details[i].builtin });
                    }
                    catError.text = "";
                }

                function addNewCategory() {
                    var msg = app.addCategory(editingType, newCatField.text);
                    if (msg) catError.text = msg;
                    else newCatField.text = "";
                }

                Component.onCompleted: catLayout.reloadCategories()
                Connections {
                    target: app
                    function onCategoriesChanged() { catLayout.reloadCategories() }
                }

                RowLayout {
                    Layout.fillWidth: true
                    ButtonGroup { id: catTypeGroup }
                    AppRadioButton {
                        id: catExpense
                        text: qsTr("支出分类")
                        checked: true
                        ButtonGroup.group: catTypeGroup
                        onCheckedChanged: if (checked) { editingType = 0; catLayout.reloadCategories() }
                    }
                    AppRadioButton {
                        text: qsTr("收入分类")
                        ButtonGroup.group: catTypeGroup
                        onCheckedChanged: if (checked) { editingType = 1; catLayout.reloadCategories() }
                    }
                }

                ListView {
                    Layout.fillWidth: true
                    Layout.fillHeight: true
                    clip: true
                    model: ListModel { id: catModel }
                    delegate: AppListItem {
                        width: ListView.view.width
                        height: 50
                        RowLayout {
                            anchors.fill: parent
                            anchors.margins: 8
                            Label {
                                Layout.fillWidth: true
                                text: model.name
                                font.pixelSize: 15
                            }
                            Label {
                                text: model.builtin ? qsTr("内置") : ""
                                color: theme.textSub
                                font.pixelSize: 11
                            }
                            SecondaryButton {
                                text: qsTr("删除")
                                enabled: !model.builtin
                                onClicked: app.removeCategory(editingType, model.name)
                            }
                        }
                    }
                }

                RowLayout {
                    Layout.fillWidth: true
                    AppTextField {
                        id: newCatField
                        Layout.fillWidth: true
                        placeholderText: qsTr("新分类名称")
                        onAccepted: catLayout.addNewCategory()
                    }
                    SecondaryButton {
                        text: qsTr("添加")
                        onClicked: catLayout.addNewCategory()
                    }
                }

                Label {
                    id: catError
                    color: theme.expense
                    font.pixelSize: 12
                    visible: text.length > 0
                }
            }
        }
    }

    // 月度分类统计页
    Component {
        id: statsPage
        Page {
            background: Rectangle { color: "transparent" }
            property int statsType: 0
            property var pieSlices: []
            property var trendPoints: []
            property string trendSelectionText: ""
            property var dailyPoints: []
            property string dailySelectionText: ""
            readonly property var chartColors: [
                "#5C6BC0", "#26A69A", "#EF5350", "#FFA726", "#7E57C2",
                "#42A5F5", "#66BB6A", "#EC407A", "#8D6E63", "#9CCC65"
            ]

            function reload() {
                var details = app.monthCategoryStats(statsType);
                statsModel.clear();
                var slices = [];
                var cnt = 0;
                for (var i = 0; i < details.length; ++i) {
                    statsModel.append({
                        category: details[i].category,
                        amountText: details[i].amountText,
                        count: details[i].count,
                        percent: details[i].percent
                    });
                    slices.push({
                        category: details[i].category,
                        cents: details[i].amountCents,
                        amountText: details[i].amountText,
                        percent: details[i].percent,
                        color: chartColors[i % chartColors.length]
                    });
                    cnt += details[i].count;
                }
                pieSlices = slices;

                var series = app.monthTotalsSeries(6);
                var points = [];
                for (var j = 0; j < series.length; ++j) {
                    points.push({
                        year: series[j].year,
                        label: series[j].label,
                        cents: statsType === 1 ? series[j].incomeCents : series[j].expenseCents,
                        text: statsType === 1 ? series[j].incomeText : series[j].expenseText
                    });
                }
                trendPoints = points;
                var latest = points.length > 0 ? points[points.length - 1] : null;
                trendSelectionText = latest ? latest.year + qsTr("年") + latest.label + "  " + latest.text : "";

                var dailySeries = app.monthDailyExpenseSeries();
                var daily = [];
                for (var d = 0; d < dailySeries.length; ++d) {
                    daily.push({
                        label: dailySeries[d].label,
                        cents: dailySeries[d].cents,
                        text: dailySeries[d].text
                    });
                }
                dailyPoints = daily;
                dailySelectionText = qsTr("点选柱条查看当日金额");

                totalLabel.text = app.monthTotalText(statsType);
                countLabel.text = qsTr("共 ") + cnt + qsTr(" 笔");
                balanceLabel.text = qsTr("结余 ") + app.monthBalanceText();
                averageLabel.text = qsTr("日均支出 ") + app.dailyAverageText();
                refreshBudgetCard();
            }

            // 金额运算全部在 C++ 以分完成，QML 只消费字符串与整数百分比
            function refreshBudgetCard() {
                var info = app.budgetInfo(statsType);
                budgetInput.text = info.budgetText;
                budgetHint.text = info.hint;
                budgetHint.color = info.over ? theme.expense
                    : (info.budgetText === "" ? theme.textSub : theme.income);
                budgetBarFill.width = budgetBar.width * Math.min(100, info.percent) / 100;
            }

            header: AppToolBar {
                AppHeaderRow {
                    SquareBack {
                        onClicked: stack.pop()
                    }
                    HeaderLabel {
                        Layout.fillWidth: true
                        horizontalAlignment: Qt.AlignHCenter
                        text: qsTr("分类统计")
                        font.pixelSize: 18
                        font.bold: true
                    }
                    HeaderButton {
                        text: qsTr("图表 ›")
                        onClicked: stack.push(chartsPage)
                    }
                }
            }

            Flickable {
                id: statsFlick
                anchors.fill: parent
                anchors.margins: 12
                clip: true
                boundsBehavior: Flickable.StopAtBounds
                contentWidth: width
                contentHeight: statsContent.implicitHeight + 4

                ColumnLayout {
                    id: statsContent
                    width: statsFlick.width
                    spacing: 10

                RowLayout {
                    Layout.fillWidth: true
                    ButtonGroup { id: statsTypeGroup }
                    AppRadioButton {
                        text: qsTr("支出统计")
                        checked: true
                        ButtonGroup.group: statsTypeGroup
                        onCheckedChanged: if (checked) { statsType = 0; reload() }
                    }
                    AppRadioButton {
                        text: qsTr("收入统计")
                        ButtonGroup.group: statsTypeGroup
                        onCheckedChanged: if (checked) { statsType = 1; reload() }
                    }
                }

                Label {
                    text: app.currentYear + qsTr("年") + app.currentMonth + qsTr("月")
                    color: theme.textSub
                    font.pixelSize: 13
                }

                RowLayout {
                    Layout.fillWidth: true
                    Label {
                        id: totalLabel
                        font.pixelSize: 24
                        font.bold: true
                        color: statsType === 1 ? theme.income : theme.expense
                    }
                    Label {
                        id: countLabel
                        color: theme.textSub
                        font.pixelSize: 12
                    }
                }

                RowLayout {
                    Layout.fillWidth: true
                    Label {
                        id: balanceLabel
                        color: "#666"
                        font.pixelSize: 13
                    }
                    Label {
                        id: averageLabel
                        Layout.fillWidth: true
                        horizontalAlignment: Qt.AlignRight
                        color: "#666"
                        font.pixelSize: 13
                    }
                }

                AppCard {
                    Layout.fillWidth: true
                    Layout.preferredHeight: 132
                    ColumnLayout {
                        anchors.fill: parent
                        anchors.margins: 8
                        spacing: 6
                        RowLayout {
                            Layout.fillWidth: true
                            Label {
                                text: statsType === 1 ? qsTr("收入预算") : qsTr("支出预算")
                                font.pixelSize: 14
                                font.bold: true
                            }
                        }
                        Rectangle {
                            id: budgetBar
                            Layout.fillWidth: true
                            Layout.preferredHeight: 8
                            radius: 4
                            color: theme.line
                            Rectangle {
                                id: budgetBarFill
                                height: parent.height
                                radius: 4
                                color: budgetHint.color
                                width: 0
                            }
                        }
                        Label {
                            id: budgetHint
                            Layout.fillWidth: true
                            font.pixelSize: 12
                            wrapMode: Text.Wrap
                        }
                        RowLayout {
                            Layout.fillWidth: true
                            AppTextField {
                                id: budgetInput
                                Layout.fillWidth: true
                                placeholderText: qsTr("本月预算（元），留空清除")
                                inputMethodHints: Qt.ImhFormattedNumbersOnly
                                        onAccepted: applyBudget()
                            }
                            SecondaryButton {
                                text: qsTr("设置")
                                onClicked: applyBudget()
                            }
                        }
                        function applyBudget() {
                            var msg = app.setBudget(statsType, budgetInput.text);
                            if (msg) toast.text = msg, toast.visible = true, toastTimer.restart();
                            else reload();
                        }
                        Connections {
                            target: app
                            function onBudgetChanged() { refreshBudgetCard() }
                        }
                    }
                }

                TrendChartCard {
                    chartType: statsType
                    points: trendPoints
                    selectionText: trendSelectionText
                }

                DailyExpenseChartCard {
                    points: dailyPoints
                    selectionText: dailySelectionText
                }

                CategoryPieCard {
                    chartType: statsType
                    slices: pieSlices
                    totalText: app.monthTotalText(statsType)
                }

                Item {
                    property int listHeight: statsModel.count > 0
                        ? Math.min(360, statsModel.count * 56 + 8) : 80
                    Layout.fillWidth: true
                    Layout.preferredHeight: listHeight
                    implicitHeight: listHeight
                    ListView {
                        id: statsList
                        anchors.fill: parent
                        clip: true
                        model: ListModel { id: statsModel }
                        delegate: ColumnLayout {
                            width: ListView.view.width
                            spacing: 4
                            RowLayout {
                                Layout.fillWidth: true
                                Label {
                                    Layout.fillWidth: true
                                    text: model.category
                                    font.pixelSize: 15
                                }
                                Label {
                                    text: model.count + qsTr(" 笔")
                                    color: theme.textSub
                                    font.pixelSize: 12
                                }
                                Label {
                                    Layout.preferredWidth: 96
                                    horizontalAlignment: Text.AlignRight
                                    text: model.amountText
                                    font.pixelSize: 15
                                    font.bold: true
                                    color: statsType === 1 ? theme.income : theme.expense
                                }
                                Label {
                                    Layout.preferredWidth: 44
                                    horizontalAlignment: Qt.AlignRight
                                    text: model.percent + "%"
                                    color: theme.textSub
                                    font.pixelSize: 12
                                }
                            }
                            Rectangle {
                                Layout.fillWidth: true
                                height: 6
                                radius: 3
                                color: theme.line
                                Rectangle {
                                    width: parent.width * Math.min(100, model.percent) / 100
                                    height: parent.height
                                    radius: 3
                                    opacity: 0.55
                                    color: statsType === 1 ? theme.income : theme.expense
                                }
                            }
                        }
                    }
                    Label {
                        anchors.centerIn: parent
                        visible: statsModel.count === 0
                        text: qsTr("本月暂无可统计的数据")
                        color: theme.textSub
                    }
                }
                }
            }

            Component.onCompleted: reload()
        }
    }

    // 统计图：近 6 个月总额折线图 + 当月分类占比环形饼图
    Component {
        id: chartsPage
        Page {
            background: Rectangle { color: "transparent" }
            property int chartType: 0
            property var pieSlices: []
            property var trendPoints: []
            property string trendSelectionLabel: ""
            property var dailyPoints: []
            property string dailySelectionText: ""
            readonly property var chartColors: [
                "#5C6BC0", "#26A69A", "#EF5350", "#FFA726", "#7E57C2",
                "#42A5F5", "#66BB6A", "#EC407A", "#8D6E63", "#9CCC65"
            ]

            // 金额全部来自 C++：分用于图形坐标，元字符串用于文字标注，QML 不做金额运算。
            function reload() {
                var details = app.monthCategoryStats(chartType);
                var slices = [];
                for (var i = 0; i < details.length; ++i) {
                    slices.push({
                        category: details[i].category,
                        cents: details[i].amountCents,
                        amountText: details[i].amountText,
                        percent: details[i].percent,
                        color: chartColors[i % chartColors.length]
                    });
                }
                pieSlices = slices;
                pieCanvas.requestPaint();

                var series = app.monthTotalsSeries(6);
                var points = [];
                for (var j = 0; j < series.length; ++j) {
                    points.push({
                        year: series[j].year,
                        label: series[j].label,
                        cents: chartType === 1 ? series[j].incomeCents : series[j].expenseCents,
                        text: chartType === 1 ? series[j].incomeText : series[j].expenseText
                    });
                }
                trendPoints = points;
                var latest = trendPoints.length > 0 ? trendPoints[trendPoints.length - 1] : null;
                trendSelectionLabel = latest ? latest.year + qsTr("年") + latest.label + "  " + latest.text : "";
                trendCanvas.requestPaint();

                var dailySeries = app.monthDailyExpenseSeries();
                var daily = [];
                for (var d = 0; d < dailySeries.length; ++d) {
                    daily.push({
                        label: dailySeries[d].label,
                        cents: dailySeries[d].cents,
                        text: dailySeries[d].text
                    });
                }
                dailyPoints = daily;
                dailySelectionText = qsTr("点选柱条查看当日金额");
            }

            header: AppToolBar {
                AppHeaderRow {
                    SquareBack {
                        onClicked: stack.pop()
                    }
                    HeaderLabel {
                        Layout.fillWidth: true
                        horizontalAlignment: Qt.AlignHCenter
                        text: qsTr("统计图表")
                        font.pixelSize: 18
                        font.bold: true
                    }
                }
            }

            Flickable {
                id: chartsFlick
                anchors.fill: parent
                anchors.margins: 12
                clip: true
                boundsBehavior: Flickable.StopAtBounds
                contentWidth: width
                contentHeight: chartsContent.implicitHeight + 4

                ColumnLayout {
                    id: chartsContent
                    width: chartsFlick.width
                    spacing: 10

                    RowLayout {
                        Layout.fillWidth: true
                        ButtonGroup { id: chartTypeGroup }
                        AppRadioButton {
                            text: qsTr("支出")
                            checked: true
                            ButtonGroup.group: chartTypeGroup
                            onCheckedChanged: if (checked) { chartType = 0; reload() }
                        }
                        AppRadioButton {
                            text: qsTr("收入")
                            ButtonGroup.group: chartTypeGroup
                            onCheckedChanged: if (checked) { chartType = 1; reload() }
                        }
                        Label {
                            Layout.fillWidth: true
                            horizontalAlignment: Qt.AlignRight
                            text: app.currentYear + qsTr("年") + app.currentMonth + qsTr("月")
                            color: theme.textSub
                            font.pixelSize: 12
                        }
                    }

                    AppCard {
                        Layout.fillWidth: true
                        Layout.preferredHeight: 240
                        implicitHeight: 240

                        ColumnLayout {
                            anchors.fill: parent
                            anchors.margins: 10
                            spacing: 6

                            RowLayout {
                                Layout.fillWidth: true
                                Label {
                                    text: chartType === 0 ? qsTr("近6个月支出总额") : qsTr("近6个月收入总额")
                                    font.pixelSize: 14
                                    font.bold: true
                                }
                                Item { Layout.fillWidth: true }
                                Label {
                                    text: trendSelectionLabel
                                    color: chartType === 1 ? theme.income : theme.expense
                                    font.pixelSize: 12
                                    font.bold: true
                                }
                            }

                            Canvas {
                                id: trendCanvas
                                Layout.fillWidth: true
                                Layout.preferredHeight: 190
                                height: 190
                                contextType: "2d"
                                antialiasing: true

                                property real padLeft: 16
                                property real padRight: 16
                                property real padTop: 14
                                property real padBottom: 28
                                property color lineColor: chartType === 1 ? theme.income : theme.expense

                                onPaint: {
                                    var ctx = getContext("2d");
                                    ctx.clearRect(0, 0, width, height);
                                    var plotW = width - padLeft - padRight;
                                    var plotH = height - padTop - padBottom;

                                    ctx.strokeStyle = theme.line;
                                    ctx.lineWidth = 1;
                                    for (var g = 0; g <= 3; ++g) {
                                        var gy = padTop + plotH * g / 3;
                                        ctx.beginPath();
                                        ctx.moveTo(padLeft, gy);
                                        ctx.lineTo(width - padRight, gy);
                                        ctx.stroke();
                                    }

                                    var pts = trendPoints;
                                    if (pts.length === 0) {
                                        ctx.fillStyle = theme.textSub;
                                        ctx.font = "12px sans-serif";
                                        ctx.textAlign = "center";
                                        ctx.fillText(qsTr("暂无趋势数据"), width / 2, height / 2);
                                        return;
                                    }

                                    var maxCents = 1;
                                    for (var m = 0; m < pts.length; ++m) {
                                        if (pts[m].cents > maxCents) maxCents = pts[m].cents;
                                    }
                                    maxCents = maxCents * 1.2;

                                    var xs = [], ys = [];
                                    for (var i = 0; i < pts.length; ++i) {
                                        xs.push(pts.length === 1 ? padLeft + plotW / 2
                                                                  : padLeft + plotW * i / (pts.length - 1));
                                        ys.push(padTop + plotH * (1 - pts[i].cents / maxCents));
                                    }

                                    var gradient = ctx.createLinearGradient(0, padTop, 0, padTop + plotH);
                                    gradient.addColorStop(0, chartType === 1
                                        ? "rgba(198,40,40,0.20)" : "rgba(46,125,50,0.20)");
                                    gradient.addColorStop(1, "rgba(255,255,255,0)");
                                    ctx.beginPath();
                                    ctx.moveTo(xs[0], padTop + plotH);
                                    for (var a = 0; a < xs.length; ++a) ctx.lineTo(xs[a], ys[a]);
                                    ctx.lineTo(xs[xs.length - 1], padTop + plotH);
                                    ctx.closePath();
                                    ctx.fillStyle = gradient;
                                    ctx.fill();

                                    ctx.beginPath();
                                    ctx.moveTo(xs[0], ys[0]);
                                    for (var b = 1; b < xs.length; ++b) ctx.lineTo(xs[b], ys[b]);
                                    ctx.strokeStyle = lineColor;
                                    ctx.lineWidth = 2.5;
                                    ctx.stroke();

                                    for (var k = 0; k < xs.length; ++k) {
                                        ctx.beginPath();
                                        ctx.arc(xs[k], ys[k], 3.5, 0, Math.PI * 2);
                                        ctx.fillStyle = "#FFFFFF";
                                        ctx.fill();
                                        ctx.strokeStyle = lineColor;
                                        ctx.lineWidth = 2;
                                        ctx.stroke();
                                        ctx.textAlign = "center";
                                        ctx.fillStyle = theme.textSub;
                                        ctx.font = "10px sans-serif";
                                        ctx.fillText(pts[k].label, xs[k], height - 8);
                                        ctx.fillStyle = lineColor;
                                        ctx.font = "bold 9px sans-serif";
                                        ctx.fillText(pts[k].text, xs[k], Math.max(11, ys[k] - 8));
                                    }
                                }

                                MouseArea {
                                    anchors.fill: parent
                                    onClicked: {
                                        if (trendPoints.length === 0) return;
                                        var plotW = trendCanvas.width - trendCanvas.padLeft - trendCanvas.padRight;
                                        var ratio = (mouse.x - trendCanvas.padLeft) / plotW;
                                        var idx = Math.round(ratio * (trendPoints.length - 1));
                                        if (idx < 0) idx = 0;
                                        if (idx >= trendPoints.length) idx = trendPoints.length - 1;
                                        var picked = trendPoints[idx];
                                        trendSelectionLabel = picked.year + qsTr("年") + picked.label
                                            + "  " + picked.text;
                                    }
                                }
                            }
                        }
                    }

                    DailyExpenseChartCard {
                        points: dailyPoints
                        selectionText: dailySelectionText
                    }

                    AppCard {
                        Layout.fillWidth: true
                        Layout.preferredHeight: 340
                        implicitHeight: 340

                        ColumnLayout {
                            anchors.fill: parent
                            anchors.margins: 10
                            spacing: 6

                            RowLayout {
                                Layout.fillWidth: true
                                Label {
                                    text: chartType === 0 ? qsTr("消费分类占比") : qsTr("收入分类占比")
                                    font.pixelSize: 14
                                    font.bold: true
                                }
                                Item { Layout.fillWidth: true }
                                Label {
                                    text: qsTr("合计 ") + app.monthTotalText(chartType)
                                    color: theme.textSub
                                    font.pixelSize: 12
                                }
                            }

                            Canvas {
                                id: pieCanvas
                                Layout.fillWidth: true
                                Layout.preferredHeight: 170
                                height: 170
                                contextType: "2d"
                                antialiasing: true

                                onPaint: {
                                    var ctx = getContext("2d");
                                    ctx.clearRect(0, 0, width, height);
                                    var cx = width / 2;
                                    var cy = height / 2;
                                    var r = Math.min(width * 0.38, height * 0.44);
                                    var inner = r * 0.58;
                                    var data = pieSlices;
                                    var total = 0;
                                    for (var i = 0; i < data.length; ++i) total += data[i].cents;

                                    if (total <= 0) {
                                        ctx.strokeStyle = theme.line;
                                        ctx.lineWidth = r - inner;
                                        ctx.beginPath();
                                        ctx.arc(cx, cy, (r + inner) / 2, 0, Math.PI * 2);
                                        ctx.stroke();
                                        ctx.fillStyle = theme.textSub;
                                        ctx.font = "12px sans-serif";
                                        ctx.textAlign = "center";
                                        ctx.fillText(qsTr("本月暂无分类数据"), cx, cy + 4);
                                        return;
                                    }

                                    var start = -Math.PI / 2;
                                    for (var j = 0; j < data.length; ++j) {
                                        var sweep = data[j].cents / total * Math.PI * 2;
                                        ctx.beginPath();
                                        ctx.arc(cx, cy, r, start, start + sweep);
                                        ctx.arc(cx, cy, inner, start + sweep, start, true);
                                        ctx.closePath();
                                        ctx.fillStyle = data[j].color;
                                        ctx.fill();
                                        ctx.strokeStyle = "#FFFFFF";
                                        ctx.lineWidth = 1.5;
                                        ctx.stroke();
                                        start += sweep;
                                    }

                                    ctx.textAlign = "center";
                                    ctx.fillStyle = theme.textMain;
                                    ctx.font = "11px sans-serif";
                                    ctx.fillText(qsTr("合计"), cx, cy - 6);
                                    ctx.fillStyle = chartType === 1 ? theme.income : theme.expense;
                                    ctx.font = "bold 14px sans-serif";
                                    ctx.fillText(app.monthTotalText(chartType), cx, cy + 12);
                                }
                            }

                            GridLayout {
                                Layout.fillWidth: true
                                Layout.alignment: Qt.AlignTop
                                Layout.topMargin: 4
                                columns: width > 340 ? 2 : 1
                                rowSpacing: 4
                                columnSpacing: 12
                                Repeater {
                                    model: pieSlices
                                    RowLayout {
                                        Layout.fillWidth: true
                                        spacing: 4
                                        Rectangle {
                                            Layout.preferredWidth: 10
                                            Layout.preferredHeight: 10
                                            radius: 3
                                            color: modelData.color
                                        }
                                        Label {
                                            Layout.fillWidth: true
                                            text: modelData.category
                                            font.pixelSize: 11
                                            elide: Text.ElideRight
                                        }
                                        Label {
                                            text: modelData.percent + "%"
                                            color: theme.textSub
                                            font.pixelSize: 10
                                        }
                                        Label {
                                            text: modelData.amountText
                                            font.pixelSize: 11
                                            font.bold: true
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Component.onCompleted: reload()
            Connections {
                target: app
                function onMonthChanged() { reload() }
            }
        }
    }

    // 当月日历：点击某天查看当天收入支出明细
    Component {
        id: calendarPage
        Page {
            background: Rectangle { color: "transparent" }
            property int selectedDay: 0
            property var dailyMap: ({})

            function reload() {
                dailyMap = app.monthDailyMap();
                // 默认选中今天（仅当查看的是当月），否则选中 1 号
                var today = new Date();
                selectedDay = (app.currentYear === today.getFullYear()
                               && app.currentMonth === today.getMonth() + 1)
                    ? today.getDate() : 1;
                selectDay(selectedDay);
            }

            function selectDay(day) {
                selectedDay = day;
                dayModel.clear();
                var items = app.transactionsOnDay(day);
                for (var i = 0; i < items.length; ++i) {
                    dayModel.append({
                        type: items[i].type,
                        amountText: items[i].amountText,
                        category: items[i].category,
                        note: items[i].note,
                        dateText: items[i].dateText
                    });
                }
                var info = dailyMap[String(day)] || {};
                infoIncome.text = info.incomeText || "";
                infoExpense.text = info.expenseText || "";
            }

            header: AppToolBar {
                AppHeaderRow {
                    SquareBack {
                        onClicked: stack.pop()
                    }
                    SquareArrowButton {
                        leftArrow: true
                        onClicked: {
                            var y = app.currentYear;
                            var m = app.currentMonth - 1;
                            if (m < 1) { m = 12; y -= 1; }
                            app.currentYear = y;
                            app.currentMonth = m;
                        }
                    }
                    HeaderLabel {
                        Layout.fillWidth: true
                        horizontalAlignment: Qt.AlignHCenter
                        text: app.currentYear + qsTr("年") + "\n" + app.currentMonth + qsTr("月")
                        font.pixelSize: 13
                        font.bold: true
                    }
                    SquareArrowButton {
                        leftArrow: false
                        enabled: app.canGoNextMonth
                        onClicked: {
                            if (!app.canGoNextMonth) return;
                            var y = app.currentYear;
                            var m = app.currentMonth + 1;
                            if (m > 12) { m = 1; y += 1; }
                            app.currentYear = y;
                            app.currentMonth = m;
                        }
                    }
                }
            }

            ColumnLayout {
                anchors.fill: parent
                anchors.margins: 12
                spacing: 8

                RowLayout {
                    Layout.fillWidth: true
                    Repeater {
                        model: ["日", "一", "二", "三", "四", "五", "六"]
                        Label {
                            Layout.fillWidth: true
                            horizontalAlignment: Qt.AlignHCenter
                            text: modelData
                            color: theme.textSub
                            font.pixelSize: 12
                        }
                    }
                }

                Grid {
                    id: dayGrid
                    Layout.fillWidth: true
                    columns: 7
                    rows: 6
                    spacing: 2
                    property int firstWeekday: {
                        var d = new Date(app.currentYear, app.currentMonth - 1, 1);
                        return d.getDay();
                    }
                    property int daysInMonth: {
                        var d = new Date(app.currentYear, app.currentMonth, 0);
                        return d.getDate();
                    }

                    Repeater {
                        model: 42
                        Rectangle {
                            id: dayCell
                            readonly property int dayValue: index - dayGrid.firstWeekday + 1
                            readonly property bool inMonth: dayValue >= 1 && dayValue <= dayGrid.daysInMonth
                            width: (dayGrid.width - dayGrid.spacing * 6) / 7
                            height: 52
                            radius: 10
                            color: dayValue === selectedDay ? theme.primary : theme.surface
                            border.color: dayValue === selectedDay ? theme.primary : theme.line
                            border.width: 1
                            opacity: inMonth ? 1 : 0
                            MouseArea {
                                anchors.fill: parent
                                enabled: parent.inMonth
                                onClicked: selectDay(parent.dayValue)
                            }
                            ColumnLayout {
                                anchors.fill: parent
                                anchors.margins: 2
                                spacing: 0
                                                              Label {
                                    horizontalAlignment: Qt.AlignHCenter
                                    text: dayCell.inMonth ? String(dayCell.dayValue) + qsTr("日") : ""
                                    font.pixelSize: 13
                                    font.bold: dayCell.dayValue === selectedDay
                                    color: dayCell.dayValue === selectedDay ? "#FFFFFF" : theme.textMain
                                }
                                Label {
                                    Layout.fillWidth: true
                                    horizontalAlignment: Qt.AlignHCenter
                                    font.pixelSize: 9
                                    color: dayCell.dayValue === selectedDay ? "#FFD9D4" : theme.expense
                                    text: {
                                        var info = dailyMap[String(dayCell.dayValue)];
                                        return info && info.expenseText ? "-" + info.expenseText : "";
                                    }
                                }
                                Label {
                                    Layout.fillWidth: true
                                    horizontalAlignment: Qt.AlignHCenter
                                    font.pixelSize: 9
                                    color: dayCell.dayValue === selectedDay ? "#DFF5EC" : theme.income
                                    text: {
                                        var info = dailyMap[String(dayCell.dayValue)];
                                        return info && info.incomeText ? "+" + info.incomeText : "";
                                    }
                                }
                            }
                        }
                    }
                }

                AppCard {
                    Layout.fillWidth: true
                    Layout.preferredHeight: 48
                    RowLayout {
                        anchors.fill: parent
                        anchors.margins: 8
                        Label {
                            text: selectedDay + qsTr("日")
                            font.bold: true
                            font.pixelSize: 14
                        }
                        Label {
                            Layout.fillWidth: true
                            horizontalAlignment: Qt.AlignRight
                            text: qsTr("收 ") + (infoIncome.text || "0.00")
                                + qsTr("   支 ") + (infoExpense.text || "0.00")
                            font.pixelSize: 12
                            color: "#666"
                        }
                        Label { id: infoIncome; visible: false; text: "" }
                        Label { id: infoExpense; visible: false; text: "" }
                    }
                }

                Item {
                    Layout.fillWidth: true
                    Layout.fillHeight: true
                    ListView {
                        anchors.fill: parent
                        clip: true
                        model: ListModel { id: dayModel }
                        delegate: AppListItem {
                            width: ListView.view.width
                            height: 46
                            // 与主列表一致：纯 anchors，金额列固定宽贴右（避免嵌套
                            // ColumnLayout 的 fillWidth 在某些平台不生效导致金额参差）
                            Item {
                                anchors.fill: parent
                                anchors.margins: 6
                                Label {
                                    id: dayAmount
                                    width: 96
                                    anchors.right: parent.right
                                    anchors.verticalCenter: parent.verticalCenter
                                    horizontalAlignment: Text.AlignRight
                                    text: (model.type === 1 ? "+" : "-") + model.amountText
                                    color: model.type === 1 ? theme.income : theme.expense
                                    font.pixelSize: 14
                                    font.bold: true
                                }
                                Column {
                                    anchors.left: parent.left
                                    anchors.right: dayAmount.left
                                    anchors.rightMargin: 8
                                    anchors.verticalCenter: parent.verticalCenter
                                    spacing: 1
                                    Label {
                                        width: parent.width
                                        text: model.category + (model.note ? "  " + model.note : "")
                                        font.pixelSize: 14
                                        elide: Text.ElideRight
                                    }
                                    Label {
                                        width: parent.width
                                        text: model.dateText
                                        font.pixelSize: 10
                                        color: theme.textSub
                                        elide: Text.ElideRight
                                    }
                                }
                            }
                        }
                    }
                    Label {
                        anchors.centerIn: parent
                        visible: dayModel.count === 0
                        text: qsTr("当天没有账目")
                        color: theme.textSub
                    }
                }
            }

            Component.onCompleted: reload()
            Connections {
                target: app
                function onMonthChanged() { reload() }
            }
        }
    }
}

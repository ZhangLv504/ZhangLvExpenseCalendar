#include "TransactionModel.h"

#include <QDate>
#include <QDateTime>
#include "Money.h"

namespace zl {

namespace {
const char *const kWeekDayNames[] = {
    "", "一", "二", "三", "四", "五", "六", "日"
};
} // namespace

TransactionModel::TransactionModel(QObject *parent)
    : QAbstractListModel(parent)
{
}

int TransactionModel::rowCount(const QModelIndex &parent) const
{
    if (parent.isValid())
        return 0;
    return m_items.size();
}

QVariant TransactionModel::data(const QModelIndex &index, int role) const
{
    if (!index.isValid() || index.row() < 0 || index.row() >= m_items.size())
        return QVariant();

    const Transaction &tx = m_items.at(index.row());
    switch (role) {
    case IdRole:
        return QVariant::fromValue(tx.id);
    case TypeRole:
        return static_cast<int>(tx.type);
    case AmountTextRole:
        return Money::format(tx.amountCents);
    case CategoryRole:
        return tx.category;
    case NoteRole:
        return tx.note;
    case TimeTextRole:
        // 日期只到年月日：历史含时分的数据同样只显示月日
        return QDateTime::fromMSecsSinceEpoch(tx.createdMs)
            .toString(QStringLiteral("MM-dd"));
    case DayTextRole:
        // 按天分组的稳定 key，同一天账目连续排列
        return QDateTime::fromMSecsSinceEpoch(tx.createdMs)
            .date().toString(QStringLiteral("yyyy-MM-dd"));
    case DayLabelRole: {
        const QDate date = QDateTime::fromMSecsSinceEpoch(tx.createdMs).date();
        const int weekDay = date.dayOfWeek();
        return QStringLiteral("%1月%2日 周%3")
            .arg(date.month()).arg(date.day())
            .arg(QString::fromUtf8(kWeekDayNames[weekDay]));
    }
    default:
        return QVariant();
    }
}

QHash<int, QByteArray> TransactionModel::roleNames() const
{
    return {
        { IdRole,        "txId" },
        { TypeRole,      "txType" },
        { AmountTextRole,"amountText" },
        { CategoryRole,  "category" },
        { NoteRole,      "note" },
        { TimeTextRole,  "timeText" },
        { DayTextRole,   "dayText" },
        { DayLabelRole,  "dayLabel" }
    };
}

void TransactionModel::setTransactions(const QVector<Transaction> &items)
{
    beginResetModel();
    m_items = items;
    endResetModel();
    emit countChanged();
}

Transaction TransactionModel::at(int row) const
{
    if (row < 0 || row >= m_items.size())
        return Transaction();
    return m_items.at(row);
}

int TransactionModel::count() const
{
    return m_items.size();
}

} // namespace zl

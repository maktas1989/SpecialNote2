import Foundation
import shared

public let appDateTimeFormatter: DateFormatter = {
    let formatter = DateFormatter()
    formatter.dateStyle = .short
    formatter.timeStyle = .short
    formatter.locale = Locale(identifier: "tr_TR")
    return formatter
}()

public let appDateOnlyFormatter: DateFormatter = {
    let formatter = DateFormatter()
    formatter.dateStyle = .short
    formatter.timeStyle = .none
    formatter.locale = Locale(identifier: "tr_TR")
    return formatter
}()

public let appTimeOnlyFormatter: DateFormatter = {
    let formatter = DateFormatter()
    formatter.dateStyle = .none
    formatter.timeStyle = .short
    formatter.locale = Locale(identifier: "tr_TR")
    return formatter
}()

extension Date {
    func toKotlinLocalDateTime() -> Kotlinx_datetimeLocalDateTime {
        let calendar = Calendar.current
        let year = calendar.component(.year, from: self)
        let month = calendar.component(.month, from: self)
        let day = calendar.component(.day, from: self)
        let hour = calendar.component(.hour, from: self)
        let minute = calendar.component(.minute, from: self)
        let second = calendar.component(.second, from: self)
        let nanosecond = calendar.component(.nanosecond, from: self)
        return shared.DateTimeUtil().createLocalDateTime(
            year: Int32(year),
            month: Int32(month),
            dayOfMonth: Int32(day),
            hour: Int32(hour),
            minute: Int32(minute),
            second: Int32(second),
            nanosecond: Int32(nanosecond)
        )
    }
}

extension Kotlinx_datetimeLocalDateTime {
    func toSwiftDate() -> Date {
        let dateTimeUtil = shared.DateTimeUtil()
        let currentTimeZone = dateTimeUtil.getCurrentSystemTimeZone()
        let epochMillis = dateTimeUtil.toEpochMilliseconds(
            dateTime: self,
            timeZone: currentTimeZone
        )
        let timeInterval = TimeInterval(epochMillis) / 1000.0
        return Date(timeIntervalSince1970: timeInterval)
    }

    func format() -> String {
        let swiftDate = self.toSwiftDate()
        return appDateTimeFormatter.string(from: swiftDate)
    }
    
    func formatOnlyDate() -> String {
        let swiftDate = self.toSwiftDate()
        return appDateOnlyFormatter.string(from: swiftDate)
    }

    func formatOnlyTime() -> String {
        let swiftDate = self.toSwiftDate()
        return appTimeOnlyFormatter.string(from: swiftDate)
    }
}

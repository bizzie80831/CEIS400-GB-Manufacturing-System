# GB Manufacturing Equipment Management System

## 🎉 Version 2.0 - Complete UI Redesign

A professional, modern equipment check-in/check-out system for manufacturing facilities with a stunning visual interface and complete functionality.

---

## ✨ Features

### 🔄 Equipment Check-Out
- Employee validation with credential verification
- Multi-item cart system
- Real-time availability checking
- Automatic 2-week return period
- Warehouse-specific inventory

### 📥 Equipment Check-In
- Quick ID lookup or table selection
- Live inventory display
- Status validation
- One-click processing
- Automatic table refresh

### 📊 Main Dashboard
- Clean, professional interface
- Large, descriptive action buttons
- Location tracking
- Easy navigation

---

## 🎨 Design Highlights

- **Modern Color Scheme** - Professional blue, green, and red palette
- **Intuitive Layout** - Card-based design with clear sections
- **Real-time Feedback** - Color-coded status messages
- **Hover Effects** - Interactive buttons with smooth transitions
- **Large Touch Targets** - Easy to use on any device
- **Consistent Styling** - Unified look across all screens

---

## 🚀 Quick Start

### Prerequisites
- Java 8 or higher
- Database with Equipment and MaintenanceEmployee tables
- JDBC driver for your database

### Running the Application
```bash
# Compile
javac -d bin src/*.java

# Run
java -cp bin GBMain
```

### Sample Login
Use your depot staff credentials to access the system.

---

## 📁 Project Structure

```
CEIS400 GB Manufacturing System/
├── src/
│   ├── GBMain.java              # Application entry point
│   ├── GBMainWindow.java        # Main dashboard (✨ ENHANCED)
│   ├── CheckInScreen.java       # Check-in interface (✨ NEW)
│   ├── CheckOutScreen.java      # Check-out interface (✨ ENHANCED)
│   ├── CheckInService.java      # Check-in logic
│   ├── CheckOutService.java     # Check-out logic
│   ├── Equipment.java           # Equipment entity
│   ├── EquipmentDAO.java        # Equipment data access
│   ├── MaintenanceEmployee.java # Employee entity
│   ├── MaintenanceEmployeeDAO.java # Employee data access
│   ├── DepotStaff.java         # Depot staff entity
│   ├── DepotStaffService.java  # Depot staff logic
│   ├── DepotStaffLoginScreen.java # Login screen
│   ├── ReportGenerationWindow.java # Reports screen
│   └── DBConnect.java          # Database connection
├── bin/                        # Compiled classes
├── DESIGN_IMPROVEMENTS.md      # 📖 Detailed design documentation
├── VISUAL_REFERENCE.md         # 🎨 Visual guide and specs
├── IMPLEMENTATION_NOTES.md     # 🔧 Technical details
└── README.md                   # This file
```

---

## 📚 Documentation

### For Developers
- **[IMPLEMENTATION_NOTES.md](IMPLEMENTATION_NOTES.md)** - Technical implementation details, database schema, troubleshooting
- **[VISUAL_REFERENCE.md](VISUAL_REFERENCE.md)** - UI specifications, color codes, layout details
- **[DESIGN_IMPROVEMENTS.md](DESIGN_IMPROVEMENTS.md)** - Complete overview of all improvements and features

### Key Files
- **CheckInScreen.java** - 350+ lines of modern UI code for check-in
- **CheckOutScreen.java** - 400+ lines of enhanced check-out functionality
- **GBMainWindow.java** - Professional dashboard with descriptive buttons

---

## 🎯 Use Cases Supported

✅ **Maintenance Employee checks out equipment**
- Validates employee credentials
- Verifies equipment availability
- Checks certification requirements
- Processes multiple items at once

✅ **Maintenance Employee checks in equipment**
- Quick equipment lookup
- Validates checked-out status
- Updates availability immediately
- Shows live inventory

✅ **Depot Staff searches inventory**
- Real-time equipment search
- Status indicators
- Location filtering

✅ **Depot Staff updates equipment status**
- Automatic status updates on check-in/out
- Date tracking
- Warehouse validation

✅ **Upper Management generates reports**
- Report generation window available
- Equipment usage tracking

---

## 🎨 Screenshots

### Main Dashboard
Large, descriptive buttons with icons and descriptions
- ➡ Check Out Equipment
- ⬅ Check In Equipment
- 📊 Generate Reports

### Check-Out Screen
- Employee information panel with credentials
- Equipment selection with validation
- Shopping cart table
- Bulk checkout processing

### Check-In Screen
- Equipment lookup panel
- Live checked-out equipment table
- Status indicators
- One-click check-in

---

## 🔑 Key Features

### Visual Design
- ✨ Modern color palette (Blue, Green, Orange, Red)
- ✨ Large, readable fonts (14-28pt)
- ✨ Card-based layout with borders
- ✨ Hover effects on all buttons
- ✨ Color-coded status messages
- ✨ Professional headers and footers
- ✨ Icons for visual clarity

### Functionality
- ✅ Real-time validation
- ✅ Credential checking
- ✅ Warehouse filtering
- ✅ Multi-item cart
- ✅ Status indicators
- ✅ Error handling
- ✅ Success confirmations
- ✅ Automatic date calculation

### User Experience
- 🎯 Intuitive workflows
- 🎯 Clear feedback
- 🎯 Minimal clicks required
- 🎯 Keyboard support
- 🎯 Table selection
- 🎯 One-click actions
- 🎯 Confirmation dialogs

---

## 🧪 Testing

### Test Data Required
1. At least one MaintenanceEmployee record
2. Several Equipment records with varying statuses
3. Equipment in multiple warehouses
4. Some equipment requiring certifications

### Test Scenarios
- Valid employee + valid equipment = ✅ Success
- Invalid credentials = ❌ Error shown
- Wrong warehouse = ❌ Error shown
- Equipment already out = ❌ Error shown
- Check-in available equipment = ❌ Error shown
- Multi-item checkout = ✅ Success
- Table selection = ✅ Auto-populates fields

---

## 🛠️ Configuration

### Database Connection
Edit `DBConnect.java` with your database credentials:
```java
private static final String URL = "jdbc:mysql://localhost:3306/gbmanufacturing";
private static final String USER = "your_username";
private static final String PASSWORD = "your_password";
```

### Warehouse Setup
Warehouse name is set during login via `DepotStaffLoginScreen`.

### Return Period
Default: 2 weeks from checkout
Change in `CheckOutService.java` line ~23:
```java
LocalDate returnDate = checkOutDate.plus(2, ChronoUnit.WEEKS);
```

---

## 🎓 Learning Outcomes

This project demonstrates:
- **Java Swing** - Advanced UI development
- **MVC Pattern** - Separation of concerns
- **Database Integration** - JDBC operations
- **User Experience** - Modern UI/UX principles
- **Error Handling** - Graceful failure management
- **Code Organization** - Clean architecture
- **Design Patterns** - DAO, Service layer

---

## 🤝 Contributing

This is a DeVry Software Engineering project. For improvements:
1. Review existing documentation
2. Follow established code style
3. Test thoroughly before committing
4. Update documentation for changes

---

## 📝 License

Educational project for DeVry University - CEIS400 Course

---

## 👤 Author

Robert - DeVry University Software Engineering Student

---

## 🆘 Need Help?

1. **Read the documentation** - Start with DESIGN_IMPROVEMENTS.md
2. **Check implementation notes** - IMPLEMENTATION_NOTES.md has troubleshooting
3. **Review visual specs** - VISUAL_REFERENCE.md shows all UI details
4. **Test with sample data** - Use provided SQL scripts
5. **Check error logs** - Console output shows exceptions

---

## 🎉 What's New in v2.0

### Complete Redesign
- ✨ Check-In Screen built from scratch (was just a back button!)
- ✨ Check-Out Screen enhanced with modern UI
- ✨ Main Menu transformed into professional dashboard
- ✨ Consistent color scheme across all screens
- ✨ Added 3 comprehensive documentation files

### New Features
- 🆕 Real-time equipment lookup
- 🆕 Employee credential display
- 🆕 Shopping cart model for checkout
- 🆕 Live inventory table
- 🆕 Color-coded status messages
- 🆕 Hover effects and animations
- 🆕 Confirmation dialogs
- 🆕 Remove/clear functionality

### Code Quality
- 📈 Check-In: 30 lines → 350+ lines
- 📈 Check-Out: 200 lines → 400+ lines
- 📈 Professional error handling
- 📈 Comprehensive validation
- 📈 Clean, documented code

---

## 🚀 Future Enhancements

See IMPLEMENTATION_NOTES.md for complete list of potential features:
- Barcode scanner integration
- Email notifications
- Equipment photos
- Search by name
- Dashboard statistics
- Print receipts
- And more!

---

**Built with ❤️ for manufacturing efficiency**

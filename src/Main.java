import java.text.SimpleDateFormat;
import java.util.*;


class Sale {
    int id;
    String product;
    double amount;
    Date date;
    int userId;

    public Sale(int id, String product, double amount, Date date, int userId) {
        this.id = id;
        this.product = product;
        this.amount = amount;
        this.date = date;
        this.userId = userId;
    }
}

class User {
    int id;
    String name;
    String email;
    Date registrationDate;

    public User(int id, String name, String email, Date registrationDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.registrationDate = registrationDate;
    }
}


interface IReport {
    String generate();
}


class SalesReport implements IReport {
    protected List<Sale> salesData;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public SalesReport() {
        salesData = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        cal.set(2024, 2, 15); // 15 марта 2024 (месяцы с 0)
        salesData.add(new Sale(1, "Ноутбук", 75000, cal.getTime(), 101));

        cal.set(2024, 2, 16);
        salesData.add(new Sale(2, "Мышь", 1500, cal.getTime(), 102));
        salesData.add(new Sale(3, "Клавиатура", 3500, cal.getTime(), 103));

        cal.set(2024, 2, 17);
        salesData.add(new Sale(4, "Монитор", 25000, cal.getTime(), 101));

        cal.set(2024, 2, 18);
        salesData.add(new Sale(5, "Наушники", 5000, cal.getTime(), 104));
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ОТЧЕТ ПО ПРОДАЖАМ ===\n");
        sb.append("ID\tТовар\t\tСумма\tДата\t\tUserID\n");
        for (Sale sale : salesData) {
            sb.append(sale.id).append("\t")
                    .append(sale.product).append("\t")
                    .append(sale.amount).append("\t")
                    .append(dateFormat.format(sale.date)).append("\t")
                    .append(sale.userId).append("\n");
        }
        return sb.toString();
    }

    public List<Sale> getSalesData() {
        return salesData;
    }
}

class UserReport implements IReport {
    protected List<User> usersData;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public UserReport() {
        usersData = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        cal.set(2024, 0, 10);
        usersData.add(new User(101, "Иван Петров", "ivan@mail.com", cal.getTime()));

        cal.set(2024, 0, 15);
        usersData.add(new User(102, "Мария Сидорова", "maria@mail.com", cal.getTime()));

        cal.set(2024, 1, 1);
        usersData.add(new User(103, "Петр Иванов", "petr@mail.com", cal.getTime()));

        cal.set(2024, 1, 20);
        usersData.add(new User(104, "Анна Смирнова", "anna@mail.com", cal.getTime()));
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ОТЧЕТ ПО ПОЛЬЗОВАТЕЛЯМ ===\n");
        sb.append("ID\tИмя\t\tEmail\t\tДата регистрации\n");
        for (User user : usersData) {
            sb.append(user.id).append("\t")
                    .append(user.name).append("\t")
                    .append(user.email).append("\t")
                    .append(dateFormat.format(user.registrationDate)).append("\n");
        }
        return sb.toString();
    }
}


abstract class ReportDecorator implements IReport {
    protected IReport report;

    public ReportDecorator(IReport report) {
        this.report = report;
    }

    @Override
    public String generate() {
        return report.generate();
    }
}


class DateFilterDecorator extends ReportDecorator {
    private Date startDate;
    private Date endDate;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public DateFilterDecorator(IReport report, Date startDate, Date endDate) {
        super(report);
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Override
    public String generate() {
        if (report instanceof SalesReport) {
            SalesReport salesReport = (SalesReport) report;
            List<Sale> filtered = new ArrayList<>();
            for (Sale sale : salesReport.getSalesData()) {
                if (!sale.date.before(startDate) && !sale.date.after(endDate)) {
                    filtered.add(sale);
                }
            }
            return formatFilteredReport(filtered);
        }
        return super.generate() + "\n[Фильтр по датам: с " + dateFormat.format(startDate) + " по " + dateFormat.format(endDate) + "]";
    }

    private String formatFilteredReport(List<Sale> filteredSales) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat df = new SimpleDateFormat("dd.MM.yyyy");
        sb.append("=== ОТЧЕТ (фильтр по датам) ===\n");
        sb.append("ID\tТовар\t\tСумма\tДата\t\tUserID\n");
        for (Sale sale : filteredSales) {
            sb.append(sale.id).append("\t")
                    .append(sale.product).append("\t")
                    .append(sale.amount).append("\t")
                    .append(df.format(sale.date)).append("\t")
                    .append(sale.userId).append("\n");
        }
        return sb.toString();
    }
}


class SortingDecorator extends ReportDecorator {
    private String criterion;

    public SortingDecorator(IReport report, String criterion) {
        super(report);
        this.criterion = criterion;
    }

    @Override
    public String generate() {
        if (report instanceof SalesReport) {
            SalesReport salesReport = (SalesReport) report;
            List<Sale> sorted = new ArrayList<>(salesReport.getSalesData());

            if (criterion.equalsIgnoreCase("amount")) {
                sorted.sort((a, b) -> Double.compare(a.amount, b.amount));
            } else if (criterion.equalsIgnoreCase("date")) {
                sorted.sort((a, b) -> a.date.compareTo(b.date));
            }

            return formatSortedReport(sorted);
        }
        return super.generate() + "\n[Сортировка по: " + criterion + "]";
    }

    private String formatSortedReport(List<Sale> sortedSales) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat df = new SimpleDateFormat("dd.MM.yyyy");
        sb.append("=== ОТЧЕТ (сортировка по ").append(criterion).append(") ===\n");
        sb.append("ID\tТовар\t\tСумма\tДата\t\tUserID\n");
        for (Sale sale : sortedSales) {
            sb.append(sale.id).append("\t")
                    .append(sale.product).append("\t")
                    .append(sale.amount).append("\t")
                    .append(df.format(sale.date)).append("\t")
                    .append(sale.userId).append("\n");
        }
        return sb.toString();
    }
}


class AmountFilterDecorator extends ReportDecorator {
    private double minAmount;
    private double maxAmount;

    public AmountFilterDecorator(IReport report, double minAmount, double maxAmount) {
        super(report);
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    @Override
    public String generate() {
        if (report instanceof SalesReport) {
            SalesReport salesReport = (SalesReport) report;
            List<Sale> filtered = new ArrayList<>();
            for (Sale sale : salesReport.getSalesData()) {
                if (sale.amount >= minAmount && sale.amount <= maxAmount) {
                    filtered.add(sale);
                }
            }
            return formatFilteredReport(filtered);
        }
        return super.generate() + "\n[Фильтр по сумме: от " + minAmount + " до " + maxAmount + "]";
    }

    private String formatFilteredReport(List<Sale> filteredSales) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat df = new SimpleDateFormat("dd.MM.yyyy");
        sb.append("=== ОТЧЕТ (фильтр по сумме: ").append(minAmount).append(" - ").append(maxAmount).append(") ===\n");
        sb.append("ID\tТовар\t\tСумма\tДата\t\tUserID\n");
        for (Sale sale : filteredSales) {
            sb.append(sale.id).append("\t")
                    .append(sale.product).append("\t")
                    .append(sale.amount).append("\t")
                    .append(df.format(sale.date)).append("\t")
                    .append(sale.userId).append("\n");
        }
        return sb.toString();
    }
}


class CsvExportDecorator extends ReportDecorator {
    public CsvExportDecorator(IReport report) {
        super(report);
    }

    @Override
    public String generate() {
        String content = report.generate();
        return exportToCsv(content);
    }

    private String exportToCsv(String content) {
        StringBuilder sb = new StringBuilder();
        sb.append("[CSV Export]\n");
        sb.append("ID,Product,Amount,Date,UserID\n");

        String[] lines = content.split("\n");
        for (String line : lines) {
            if (line.contains("\t")) {
                String csvLine = line.replace("\t", ",");
                sb.append(csvLine).append("\n");
            }
        }

        sb.append("[End CSV Export]\n");
        return sb.toString();
    }
}


class PdfExportDecorator extends ReportDecorator {
    public PdfExportDecorator(IReport report) {
        super(report);
    }

    @Override
    public String generate() {
        String content = report.generate();
        return exportToPdf(content);
    }

    private String exportToPdf(String content) {
        StringBuilder sb = new StringBuilder();
        sb.append("%%PDF-1.4\n");
        sb.append("[PDF Header]\n");
        sb.append("<<\n");
        sb.append("/Type /Catalog\n");
        sb.append("/Pages 1 0 R\n");
        sb.append(">>\n");
        sb.append("[PDF Content]\n");
        sb.append(content);
        sb.append("\n[PDF Footer]\n");
        sb.append("%%EOF\n");
        return sb.toString();
    }
}


class ReportClient {
    public IReport createReport(String reportType, List<String> decorators) throws Exception {
        IReport report;
        if (reportType.equalsIgnoreCase("sales")) {
            report = new SalesReport();
        } else if (reportType.equalsIgnoreCase("user")) {
            report = new UserReport();
        } else {
            throw new Exception("Неизвестный тип отчета");
        }

        for (String decorator : decorators) {
            report = applyDecorator(report, decorator);
        }

        return report;
    }

    private IReport applyDecorator(IReport report, String decoratorConfig) throws Exception {
        String[] parts = decoratorConfig.split(":");
        String decoratorType = parts[0].toLowerCase();
        String[] params = parts.length > 1 ? parts[1].split(",") : null;

        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");

        switch (decoratorType) {
            case "datefilter":
                Date start = df.parse(params[0]);
                Date end = df.parse(params[1]);
                return new DateFilterDecorator(report, start, end);
            case "sort":
                return new SortingDecorator(report, params[0]);
            case "amountfilter":
                double min = Double.parseDouble(params[0]);
                double max = Double.parseDouble(params[1]);
                return new AmountFilterDecorator(report, min, max);
            case "csv":
                return new CsvExportDecorator(report);
            case "pdf":
                return new PdfExportDecorator(report);
            default:
                return report;
        }
    }
}


interface IInternalDeliveryService {
    void deliverOrder(String orderId);
    String getDeliveryStatus(String orderId);
    double calculateCost(String orderId);
}


class InternalDeliveryService implements IInternalDeliveryService {
    private Map<String, String> orderStatuses = new HashMap<>();
    private Map<String, Double> orderCosts = new HashMap<>();

    @Override
    public void deliverOrder(String orderId) {
        System.out.println("[Internal] Начинаем доставку заказа " + orderId);
        orderStatuses.put(orderId, "В пути");
        orderCosts.put(orderId, 500.0);
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        return orderStatuses.getOrDefault(orderId, "Заказ не найден");
    }

    @Override
    public double calculateCost(String orderId) {
        return orderCosts.getOrDefault(orderId, 500.0);
    }
}


class ExternalLogisticsServiceA {
    public void shipItem(int itemId) {
        System.out.println("[ServiceA] Отправляем товар " + itemId);
    }

    public String trackShipment(int shipmentId) {
        return "[ServiceA] Статус отправки " + shipmentId + ": В пути";
    }

    public double getShippingCost(int itemId) {
        return 15.5;
    }
}

class ExternalLogisticsServiceB {
    public void sendPackage(String packageInfo) {
        System.out.println("[ServiceB] Отправляем посылку: " + packageInfo);
    }

    public String checkPackageStatus(String trackingCode) {
        return "[ServiceB] Статус " + trackingCode + ": Доставлено";
    }

    public double calculateDeliveryPrice(String packageInfo) {
        return 800.0;
    }
}

class ExpressLogisticsService {
    public void dispatch(String orderReference) {
        System.out.println("[Express] Экспресс-доставка заказа " + orderReference);
    }

    public String getTrackingInfo(String reference) {
        return "[Express] Курьер выехал, ожидайте " + reference;
    }

    public float getPrice(String orderReference) {
        return 1200.50f;
    }
}


class LogisticsAdapterA implements IInternalDeliveryService {
    private ExternalLogisticsServiceA serviceA;
    private Map<String, Integer> orderToItemMap = new HashMap<>();
    private Map<String, Integer> orderToShipmentMap = new HashMap<>();
    private int nextShipmentId = 1000;

    public LogisticsAdapterA(ExternalLogisticsServiceA serviceA) {
        this.serviceA = serviceA;
    }

    @Override
    public void deliverOrder(String orderId) {
        try {
            int itemId = Integer.parseInt(orderId.replace("ORD", ""));
            orderToItemMap.put(orderId, itemId);

            int shipmentId = nextShipmentId++;
            orderToShipmentMap.put(orderId, shipmentId);

            System.out.println("[AdapterA] Адаптируем заказ " + orderId + " для ServiceA");
            serviceA.shipItem(itemId);

            logOperation("Заказ " + orderId + " передан в ServiceA, номер отправки " + shipmentId);
        } catch (Exception ex) {
            logOperation("Ошибка при доставке заказа " + orderId + ": " + ex.getMessage());
        }
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        try {
            if (orderToShipmentMap.containsKey(orderId)) {
                int shipmentId = orderToShipmentMap.get(orderId);
                return serviceA.trackShipment(shipmentId);
            }
            return "Заказ не найден в системе ServiceA";
        } catch (Exception ex) {
            logOperation("Ошибка получения статуса " + orderId + ": " + ex.getMessage());
            return "Ошибка получения статуса";
        }
    }

    @Override
    public double calculateCost(String orderId) {
        try {
            if (orderToItemMap.containsKey(orderId)) {
                int itemId = orderToItemMap.get(orderId);
                double costInDollars = serviceA.getShippingCost(itemId);
                return costInDollars * 90; // конвертация в рубли
            }
            return 1350.0;
        } catch (Exception ex) {
            logOperation("Ошибка расчета стоимости " + orderId + ": " + ex.getMessage());
            return 0;
        }
    }

    private void logOperation(String message) {
        System.out.println("[LOG] " + new Date() + ": " + message);
    }
}

class LogisticsAdapterB implements IInternalDeliveryService {
    private ExternalLogisticsServiceB serviceB;
    private Map<String, String> orderToPackageMap = new HashMap<>();

    public LogisticsAdapterB(ExternalLogisticsServiceB serviceB) {
        this.serviceB = serviceB;
    }

    @Override
    public void deliverOrder(String orderId) {
        try {
            String packageInfo = "Package_" + orderId + "_Weight:2kg";
            orderToPackageMap.put(orderId, packageInfo);

            System.out.println("[AdapterB] Адаптируем заказ " + orderId + " для ServiceB");
            serviceB.sendPackage(packageInfo);

            logOperation("Заказ " + orderId + " передан в ServiceB");
        } catch (Exception ex) {
            logOperation("Ошибка при доставке заказа " + orderId + ": " + ex.getMessage());
        }
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        try {
            if (orderToPackageMap.containsKey(orderId)) {
                String packageInfo = orderToPackageMap.get(orderId);
                return serviceB.checkPackageStatus(packageInfo);
            }
            return "Заказ не найден в системе ServiceB";
        } catch (Exception ex) {
            logOperation("Ошибка получения статуса " + orderId + ": " + ex.getMessage());
            return "Ошибка получения статуса";
        }
    }

    @Override
    public double calculateCost(String orderId) {
        try {
            if (orderToPackageMap.containsKey(orderId)) {
                String packageInfo = orderToPackageMap.get(orderId);
                return serviceB.calculateDeliveryPrice(packageInfo);
            }
            return 800.0;
        } catch (Exception ex) {
            logOperation("Ошибка расчета стоимости " + orderId + ": " + ex.getMessage());
            return 0;
        }
    }

    private void logOperation(String message) {
        System.out.println("[LOG] " + new Date() + ": " + message);
    }
}

class ExpressLogisticsAdapter implements IInternalDeliveryService {
    private ExpressLogisticsService expressService;
    private Map<String, String> orderToReferenceMap = new HashMap<>();

    public ExpressLogisticsAdapter(ExpressLogisticsService expressService) {
        this.expressService = expressService;
    }

    @Override
    public void deliverOrder(String orderId) {
        try {
            String reference = "EXP-" + orderId;
            orderToReferenceMap.put(orderId, reference);

            System.out.println("[ExpressAdapter] Адаптируем заказ " + orderId + " для ExpressService");
            expressService.dispatch(reference);

            logOperation("Заказ " + orderId + " передан в ExpressService");
        } catch (Exception ex) {
            logOperation("Ошибка при доставке заказа " + orderId + ": " + ex.getMessage());
        }
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        try {
            if (orderToReferenceMap.containsKey(orderId)) {
                String reference = orderToReferenceMap.get(orderId);
                return expressService.getTrackingInfo(reference);
            }
            return "Заказ не найден в системе Express";
        } catch (Exception ex) {
            logOperation("Ошибка получения статуса " + orderId + ": " + ex.getMessage());
            return "Ошибка получения статуса";
        }
    }

    @Override
    public double calculateCost(String orderId) {
        try {
            if (orderToReferenceMap.containsKey(orderId)) {
                String reference = orderToReferenceMap.get(orderId);
                float cost = expressService.getPrice(reference);
                return cost;
            }
            return 1200.0;
        } catch (Exception ex) {
            logOperation("Ошибка расчета стоимости " + orderId + ": " + ex.getMessage());
            return 0;
        }
    }

    private void logOperation(String message) {
        System.out.println("[LOG] " + new Date() + ": " + message);
    }
}

// Фабрика
class DeliveryServiceFactory {
    public static IInternalDeliveryService createDeliveryService(String serviceType) {
        switch (serviceType.toLowerCase()) {
            case "internal":
                return new InternalDeliveryService();
            case "servicea":
                return new LogisticsAdapterA(new ExternalLogisticsServiceA());
            case "serviceb":
                return new LogisticsAdapterB(new ExternalLogisticsServiceB());
            case "express":
                return new ExpressLogisticsAdapter(new ExpressLogisticsService());
            default:
                throw new IllegalArgumentException("Неизвестный тип службы доставки: " + serviceType);
        }
    }
}


public class Main {
    private static SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public static void main(String[] args) {
        System.out.println("ЗАДАЧА 1: СИСТЕМА ОТЧЕТНОСТИ (ДЕКОРАТОР)");
        System.out.println("==========================================\n");

        testReportSystem();

        System.out.println("\n\nЗАДАЧА 2: СИСТЕМА ЛОГИСТИКИ (АДАПТЕР)");
        System.out.println("======================================\n");

        testDeliveryServices();
    }

    static void testReportSystem() {
        ReportClient client = new ReportClient();

        try {
            // Тест 1: Фильтр по дате
            System.out.println("ТЕСТ 1: Отчет с фильтром по дате");
            List<String> decorators1 = Arrays.asList("datefilter:2024-03-16,2024-03-17");
            IReport report1 = client.createReport("sales", decorators1);
            System.out.println(report1.generate());
            System.out.println("--------------------------------------------------");

            // Тест 2: Сортировка + CSV
            System.out.println("\nТЕСТ 2: Отчет с сортировкой и экспортом в CSV");
            List<String> decorators2 = Arrays.asList("sort:amount", "csv");
            IReport report2 = client.createReport("sales", decorators2);
            System.out.println(report2.generate());
            System.out.println("--------------------------------------------------");

            // Тест 3: Фильтр по сумме + PDF
            System.out.println("\nТЕСТ 3: Отчет с фильтром по сумме и экспортом в PDF");
            List<String> decorators3 = Arrays.asList("amountfilter:5000,30000", "pdf");
            IReport report3 = client.createReport("sales", decorators3);
            System.out.println(report3.generate());
            System.out.println("--------------------------------------------------");

            // Тест 4: Все вместе
            System.out.println("\nТЕСТ 4: Все декораторы одновременно");
            List<String> decorators4 = Arrays.asList(
                    "datefilter:2024-03-15,2024-03-18",
                    "sort:date",
                    "amountfilter:1000,50000",
                    "csv"
            );
            IReport report4 = client.createReport("sales", decorators4);
            System.out.println(report4.generate());

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    static void testDeliveryServices() {
        String[] serviceTypes = {"internal", "servicea", "serviceb", "express"};
        String testOrderId = "ORD123";

        for (String serviceType : serviceTypes) {
            System.out.println("\n--- Тестирование службы: " + serviceType + " ---");
            try {
                IInternalDeliveryService service = DeliveryServiceFactory.createDeliveryService(serviceType);

                service.deliverOrder(testOrderId);
                String status = service.getDeliveryStatus(testOrderId);
                double cost = service.calculateCost(testOrderId);

                System.out.println("Статус: " + status);
                System.out.println("Стоимость доставки: " + cost + " руб.");
                System.out.println("--------------------------------------------------");

            } catch (Exception ex) {
                System.out.println("Ошибка при тестировании " + serviceType + ": " + ex.getMessage());
            }
        }
    }
}
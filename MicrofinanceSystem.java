package assignment2;

import java.util.*;

class Customer {
    private int id;
    private String name;
    public Customer(int id, String name) {
        this.id = id;
        this.name = name;
    }
    public int getId() { return id; }
    public String getName() { return name; }
}

class LoanProduct {
    private int id;
    private String name;
    private double interestRate;  // Annual interest rate in %
    private int tenureMonths;
    public LoanProduct(int id, String name, double interestRate, int tenureMonths) {
        this.id = id;
        this.name = name;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public double getInterestRate() { return interestRate; }
    public int getTenureMonths() { return tenureMonths; }
}

class Loan {
    private int id;
    private Customer customer;
    private LoanProduct loanProduct;
    private double principal;
    private boolean approved = false;
    private boolean disbursed = false;
    private List<RepaymentSchedule> schedule = new ArrayList<>();
    private double outstandingPrincipal;
    private boolean closed = false;
    private double penalty = 0;

    public Loan(int id, Customer customer, LoanProduct loanProduct, double principal) {
        this.id = id;
        this.customer = customer;
        this.loanProduct = loanProduct;
        this.principal = principal;
        this.outstandingPrincipal = principal;
    }

    public int getId() { return id; }
    public Customer getCustomer() { return customer; }
    public LoanProduct getLoanProduct() { return loanProduct; }
    public double getPrincipal() { return principal; }
    public boolean isApproved() { return approved; }
    public boolean isDisbursed() { return disbursed; }
    public boolean isClosed() { return closed; }
    public double getOutstandingPrincipal() { return outstandingPrincipal; }
    public double getPenalty() { return penalty; }

    public void approve() {
        // Simple eligibility check: principal less than fixed max (e.g. 100000) for demo
        if(principal <= 100000) {
            approved = true;
        } else {
            approved = false;
        }
    }

    public boolean isEligible() {
        return principal <= 100000;
    }

    public void disburse() {
        if(!approved) {
            System.out.println("Loan not approved yet.");
            return;
        }
        disbursed = true;
        generateRepaymentSchedule();
    }

    private void generateRepaymentSchedule() {
        schedule.clear();
        int n = loanProduct.getTenureMonths();
        double rateMonthly = loanProduct.getInterestRate()/12/100;
        // Use EMI formula: EMI = P * r * (1+r)^n / ((1+r)^n -1)
        double emi = (principal * rateMonthly * Math.pow(1+rateMonthly, n)) / (Math.pow(1+rateMonthly, n) - 1);
        
        double principalOutstanding = principal;
        for(int i=1; i<=n; i++) {
            double interest = principalOutstanding * rateMonthly;
            double principalPart = emi - interest;
            principalOutstanding -= principalPart;
            if(principalOutstanding < 1) principalOutstanding = 0;
            schedule.add(new RepaymentSchedule(i, emi, principalPart, interest, false));
        }
        outstandingPrincipal = principal;
    }

    public void showSchedule() {
        System.out.println("Repayment Schedule:");
        System.out.printf("%-5s %-10s %-10s %-10s %-10s","Inst","EMI","Principal","Interest","Paid");
        for(RepaymentSchedule rs : schedule) {
            System.out.printf("%-5d %-10.2f %-10.2f %-10.2f %-10s",
                rs.getInstallmentNumber(), rs.getEmiAmount(), rs.getPrincipalComponent(),
                rs.getInterestComponent(), rs.isPaid() ? "Yes" : "No");
        }
    }

    public void recordRepayment(int installmentNumber, double amount) {
        if(!disbursed) {
            System.out.println("Loan is not disbursed yet.");
            return;
        }
        if(closed) {
            System.out.println("Loan already closed.");
            return;
        }
        if(installmentNumber <= 0 || installmentNumber > schedule.size()) {
            System.out.println("Invalid installment number.");
            return;
        }
        RepaymentSchedule rs = schedule.get(installmentNumber-1);
        if(rs.isPaid()) {
            System.out.println("Installment already paid.");
            return;
        }
        double expected = rs.getEmiAmount();
        if(amount < expected) {
            penalty += (expected - amount)*0.1; // 10% penalty on shortfall for demo
            System.out.println("Partial payment received. Penalty applied for shortfall.");
        }
        rs.setPaid(true);
        outstandingPrincipal -= rs.getPrincipalComponent();
        if(outstandingPrincipal < 1) {
            outstandingPrincipal = 0;
            closed = true;
            System.out.println("Loan fully repaid and now closed.");
        }
        printRepaymentReceipt(rs, amount);
    }

    private void printRepaymentReceipt(RepaymentSchedule rs, double paidAmount) {
        System.out.println("----- Repayment Receipt -----");
        System.out.println("Customer: " + customer.getName());
        System.out.println("Loan ID: " + id);
        System.out.println("Installment #: " + rs.getInstallmentNumber());
        System.out.printf("Principal Paid: %.2f", rs.getPrincipalComponent());
        System.out.printf("Interest Paid: %.2f", rs.getInterestComponent());
        if(penalty > 0) System.out.printf("Penalty: %.2f", penalty);
        System.out.printf("Total Paid: %.2f", paidAmount);
        System.out.println("-----------------------------");
    }

    public String getStatus() {
        if(closed) return "Closed";
        else if(penalty > 0) return "In Arrears";
        else if(disbursed) return "Active";
        else return "Approved (Not Disbursed)";
    }
}

class RepaymentSchedule {
    private int installmentNumber;
    private double emiAmount;
    private double principalComponent;
    private double interestComponent;
    private boolean paid;

    public RepaymentSchedule(int installmentNumber, double emiAmount, double principalComponent, double interestComponent, boolean paid) {
        this.installmentNumber = installmentNumber;
        this.emiAmount = emiAmount;
        this.principalComponent = principalComponent;
        this.interestComponent = interestComponent;
        this.paid = paid;
    }

    public int getInstallmentNumber() { return installmentNumber; }
    public double getEmiAmount() { return emiAmount; }
    public double getPrincipalComponent() { return principalComponent; }
    public double getInterestComponent() { return interestComponent; }
    public boolean isPaid() { return paid; }

    public void setPaid(boolean paid) { this.paid = paid; }
}

public class MicrofinanceSystem {
    static Scanner scanner = new Scanner(System.in);
    static Map<Integer, Customer> customers = new HashMap<>();
    static Map<Integer, LoanProduct> loanProducts = new HashMap<>();
    static Map<Integer, Loan> loans = new HashMap<>();
    static int customerIdCounter = 1;
    static int loanProductIdCounter = 1;
    static int loanIdCounter = 1;

    public static void main(String[] args) {
        while(true) {
            System.out.println("--- Microfinance System Menu ---");
            System.out.println("1. Add Customer");
            System.out.println("2. Add Loan Product");
            System.out.println("3. Approve Loan");
            System.out.println("4. Disburse Loan");
            System.out.println("5. Generate Repayment Schedule");
            System.out.println("6. Record Repayment");
            System.out.println("7. View Outstanding");
            System.out.println("8. Exit");
            System.out.print("Choose option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch(choice) {
                case 1: addCustomer(); break;
                case 2: addLoanProduct(); break;
                case 3: approveLoan(); break;
                case 4: disburseLoan(); break;
                case 5: generateSchedule(); break;
                case 6: recordRepayment(); break;
                case 7: viewOutstanding(); break;
                case 8: System.out.println("Exiting..."); return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    static void addCustomer() {
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();
        Customer c = new Customer(customerIdCounter++, name);
        customers.put(c.getId(), c);
        System.out.println("Customer added with ID: " + c.getId());
    }

    static void addLoanProduct() {
        System.out.print("Enter loan product name: ");
        String name = scanner.nextLine();
        System.out.print("Enter interest rate (annual %): ");
        double rate = scanner.nextDouble();
        System.out.print("Enter tenure (months): ");
        int tenure = scanner.nextInt();
        scanner.nextLine();
        LoanProduct lp = new LoanProduct(loanProductIdCounter++, name, rate, tenure);
        loanProducts.put(lp.getId(), lp);
        System.out.println("Loan product added with ID: " + lp.getId());
    }

    static void approveLoan() {
        System.out.print("Enter customer ID: ");
        int cid = scanner.nextInt();
        System.out.print("Enter loan product ID: ");
        int pid = scanner.nextInt();
        System.out.print("Enter loan principal amount: ");
        double principal = scanner.nextDouble();
        scanner.nextLine();

        Customer c = customers.get(cid);
        LoanProduct lp = loanProducts.get(pid);
        if(c == null || lp == null) {
            System.out.println("Invalid customer ID or loan product ID.");
            return;
        }
        Loan loan = new Loan(loanIdCounter++, c, lp, principal);
        loan.approve();
        if(loan.isApproved()) {
            loans.put(loan.getId(), loan);
            System.out.println("Loan approved with Loan ID: " + loan.getId());
        } else {
            System.out.println("Loan not eligible for approval.");
        }
    }

    static void disburseLoan() {
        System.out.print("Enter loan ID to disburse: ");
        int lid = scanner.nextInt();
        scanner.nextLine();
        Loan loan = loans.get(lid);
        if(loan == null) {
            System.out.println("Loan not found.");
            return;
        }
        loan.disburse();
        if(loan.isDisbursed()) System.out.println("Loan disbursed. Repayment schedule activated.");
    }

    static void generateSchedule() {
        System.out.print("Enter loan ID to show repayment schedule: ");
        int lid = scanner.nextInt();
        scanner.nextLine();
        Loan loan = loans.get(lid);
        if(loan == null) {
            System.out.println("Loan not found.");
            return;
        }
        if(!loan.isDisbursed()) {
            System.out.println("Loan not disbursed yet.");
            return;
        }
        loan.showSchedule();
    }

    static void recordRepayment() {
        System.out.print("Enter loan ID: ");
        int lid = scanner.nextInt();
        System.out.print("Enter installment number: ");
        int inst = scanner.nextInt();
        System.out.print("Enter amount paid: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        Loan loan = loans.get(lid);
        if(loan == null) {
            System.out.println("Loan not found.");
            return;
        }
        loan.recordRepayment(inst, amount);
    }

    static void viewOutstanding() {
        System.out.print("Enter loan ID to view status: ");
        int lid = scanner.nextInt();
        scanner.nextLine();
        Loan loan = loans.get(lid);
        if(loan == null) {
            System.out.println("Loan not found.");
            return;
        }
        System.out.println("Loan Status: " + loan.getStatus());
        System.out.printf("Outstanding Principal: %.2f", loan.getOutstandingPrincipal());
        System.out.printf("Penalty Amount: %.2f", loan.getPenalty());
    }
}
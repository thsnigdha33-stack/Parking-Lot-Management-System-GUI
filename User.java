public class User {
    private final String name;
    private final String identifier;
    private String passwordHash;
    private final String securityQuestion;
    private final String securityAnswerHash;

    User(String name, String identifier, String passwordHash, String securityQuestion, String securityAnswerHash) {
        this.name = name;
        this.identifier = identifier;
        this.passwordHash = passwordHash;
        this.securityQuestion = securityQuestion;
        this.securityAnswerHash = securityAnswerHash;
    }

    public String getName() { return name; }
    public String getIdentifier() { return identifier; }
    public String getSecurityQuestion() { return securityQuestion; }

    public boolean checkPassword(String rawPassword) {
        return passwordHash.equals(Security.hash(rawPassword));
    }

    public boolean checkSecurityAnswer(String answer) {
        return securityAnswerHash.equals(Security.hash(answer.trim().toLowerCase()));
    }

    public void setPassword(String rawPassword) {
        this.passwordHash = Security.hash(rawPassword);
    }

    String toFileString() {
        return name + "|" + identifier + "|" + passwordHash + "|" + securityQuestion + "|" + securityAnswerHash;
    }

    static User fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length != 5) return null;
        return new User(p[0], p[1], p[2], p[3], p[4]);
    }
}

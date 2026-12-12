package software.ulpgc.user.domain;

public record User(String name, String surname, String nif, String type, int schedule) {
}
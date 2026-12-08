package ua.edu.sumdu.j2se.pr4;

import java.util.UUID;

/**
 * Контракт для об'єктів предметної області, що мають унікальний ідентифікатор {@link UUID}.
 */
public interface Identifiable {

    /**
     * Повертає унікальний ідентифікатор об'єкта.
     *
     * @return унікальний {@link UUID}
     */
    UUID getUuid();
}
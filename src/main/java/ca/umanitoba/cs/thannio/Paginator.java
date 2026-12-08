package ca.umanitoba.cs.thannio;

import java.util.List;
import java.util.Scanner;

public class Paginator {

    private static final int PAGE_SIZE = 10;

    public static void display(
            String header,
            String separator,
            List<String> rows,
            Scanner scanner) {

        if (rows.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        int totalRows = rows.size();
        int totalPages = (totalRows + PAGE_SIZE - 1) / PAGE_SIZE;
        int currentPage = 1;

        while (true) {

            int start = (currentPage - 1) * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, totalRows);

            System.out.println();
            System.out.println(header);
            System.out.println(separator);

            for (int i = start; i < end; i++) {
                System.out.println(rows.get(i));
            }

            System.out.println(separator);

            System.out.printf(
                    "Page %d of %d | Showing rows %d-%d of %d%n",
                    currentPage, totalPages,
                    start + 1, end, totalRows
            );

            if (totalPages == 1) {
                return;
            }

            System.out.println(
                    "[n] Next | [p] Previous | [f] First | [l] Last"
            );

            System.out.println(
                    "[g <page>] Go to page | [q] Main menu"
            );

            while (true) {

                System.out.print("Page > ");

                if (!scanner.hasNextLine()) {
                    return;
                }

                String command = scanner.nextLine().trim();
                String[] parts = command.split("\\s+");

                if (command.equalsIgnoreCase("q")) {
                    return;

                } else if (command.equalsIgnoreCase("n")) {

                    if (currentPage < totalPages) {
                        currentPage++;
                        break;
                    }

                    System.out.println("Already on the last page.");

                } else if (command.equalsIgnoreCase("p")) {

                    if (currentPage > 1) {
                        currentPage--;
                        break;
                    }

                    System.out.println("Already on the first page.");

                } else if (command.equalsIgnoreCase("f")) {

                    currentPage = 1;
                    break;

                } else if (command.equalsIgnoreCase("l")) {

                    currentPage = totalPages;
                    break;

                } else if (parts[0].equalsIgnoreCase("g")) {

                    if (parts.length != 2) {
                        System.out.println("Usage: g <page>");
                        continue;
                    }

                    try {

                        int requestedPage = Integer.parseInt(parts[1]);

                        if (requestedPage >= 1 &&
                                requestedPage <= totalPages) {

                            currentPage = requestedPage;
                            break;

                        } else {
                            System.out.printf(
                                    "Page must be between 1 and %d.%n",
                                    totalPages
                            );
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Page must be an integer.");
                    }

                } else {
                    System.out.println("Invalid page command.");
                }
            }
        }
    }
}
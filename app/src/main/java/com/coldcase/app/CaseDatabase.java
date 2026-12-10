
package com.coldcase.app;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {
                Case.class,
                BoardTask.class,
                BoardPhoto.class,
                Evidence.class,
                Suspect.class,
                Witness.class,
                User.class,
                Report.class
        },
        version = 10,
        exportSchema = false
)
public abstract class CaseDatabase extends RoomDatabase {

    private static volatile CaseDatabase INSTANCE;

    public abstract CaseDao caseDao();
    public abstract BoardTaskDao boardTaskDao();
    public abstract BoardPhotoDao boardPhotoDao();
    public abstract EvidenceDao evidenceDao();
    public abstract SuspectDao suspectDao();
    public abstract WitnessDao witnessDao();
    public abstract UserDao userDao();
    public abstract ReportDao reportDao();

    private static final Migration MIGRATION_1_2 =
            new Migration(1, 2) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `board_tasks` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`title` TEXT, " +
                                    "`description` TEXT, " +
                                    "`status` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_2_3 =
            new Migration(2, 3) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {

                    database.execSQL(
                            "ALTER TABLE `board_tasks` ADD COLUMN `priority` TEXT"
                    );

                    database.execSQL(
                            "ALTER TABLE `board_tasks` ADD COLUMN `photoUri` TEXT"
                    );

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `board_photos` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`imageUri` TEXT, " +
                                    "`caption` TEXT, " +
                                    "`positionX` REAL NOT NULL, " +
                                    "`positionY` REAL NOT NULL, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_3_4 =
            new Migration(3, 4) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `evidence` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`title` TEXT, " +
                                    "`category` TEXT, " +
                                    "`description` TEXT, " +
                                    "`locationFound` TEXT, " +
                                    "`imageUri` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_4_5 =
            new Migration(4, 5) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "ALTER TABLE `board_tasks` ADD COLUMN `positionX` REAL NOT NULL DEFAULT 0"
                    );
                    database.execSQL(
                            "ALTER TABLE `board_tasks` ADD COLUMN `positionY` REAL NOT NULL DEFAULT 0"
                    );
                }
            };

    private static final Migration MIGRATION_5_6 =
            new Migration(5, 6) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `suspects` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`name` TEXT, " +
                                    "`age` INTEGER NOT NULL, " +
                                    "`description` TEXT, " +
                                    "`status` TEXT, " +
                                    "`imageUri` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_6_7 =
            new Migration(6, 7) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `witnesses` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`name` TEXT, " +
                                    "`age` INTEGER NOT NULL, " +
                                    "`contact` TEXT, " +
                                    "`statement` TEXT, " +
                                    "`reliability` TEXT, " +
                                    "`interviewDate` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_7_8 =
            new Migration(7, 8) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`fullName` TEXT, " +
                                    "`matricule` TEXT, " +
                                    "`password` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_8_9 =
            new Migration(8, 9) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `reports` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`title` TEXT, " +
                                    "`investigator` TEXT, " +
                                    "`reportType` TEXT, " +
                                    "`date` TEXT, " +
                                    "`content` TEXT, " +
                                    "`status` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_9_10 =
            new Migration(9, 10) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    // 1. Evidence
                    database.execSQL("CREATE TABLE IF NOT EXISTS `evidence_new` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`caseId` INTEGER NOT NULL, " +
                            "`title` TEXT, " +
                            "`category` TEXT, " +
                            "`description` TEXT, " +
                            "`locationFound` TEXT, " +
                            "`imageUri` TEXT, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`caseId`) REFERENCES `cases`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)");
                    database.execSQL("INSERT INTO `evidence_new` (`id`, `caseId`, `title`, `category`, `description`, `locationFound`, `imageUri`, `createdAt`) " +
                            "SELECT `id`, `caseId`, `title`, `category`, `description`, `locationFound`, `imageUri`, `createdAt` FROM `evidence`");
                    database.execSQL("DROP TABLE `evidence`");
                    database.execSQL("ALTER TABLE `evidence_new` RENAME TO `evidence`");
                    database.execSQL("CREATE INDEX IF NOT EXISTS `index_evidence_caseId` ON `evidence` (`caseId`)");

                    // 2. Suspects
                    database.execSQL("CREATE TABLE IF NOT EXISTS `suspects_new` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`caseId` INTEGER NOT NULL, " +
                            "`name` TEXT, " +
                            "`age` INTEGER NOT NULL, " +
                            "`description` TEXT, " +
                            "`status` TEXT, " +
                            "`imageUri` TEXT, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`caseId`) REFERENCES `cases`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)");
                    database.execSQL("INSERT INTO `suspects_new` (`id`, `caseId`, `name`, `age`, `description`, `status`, `imageUri`, `createdAt`) " +
                            "SELECT `id`, `caseId`, `name`, `age`, `description`, `status`, `imageUri`, `createdAt` FROM `suspects`");
                    database.execSQL("DROP TABLE `suspects`");
                    database.execSQL("ALTER TABLE `suspects_new` RENAME TO `suspects`");
                    database.execSQL("CREATE INDEX IF NOT EXISTS `index_suspects_caseId` ON `suspects` (`caseId`)");

                    // 3. Witnesses
                    database.execSQL("CREATE TABLE IF NOT EXISTS `witnesses_new` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`caseId` INTEGER NOT NULL, " +
                            "`name` TEXT, " +
                            "`age` INTEGER NOT NULL, " +
                            "`contact` TEXT, " +
                            "`statement` TEXT, " +
                            "`reliability` TEXT, " +
                            "`interviewDate` TEXT, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`caseId`) REFERENCES `cases`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)");
                    database.execSQL("INSERT INTO `witnesses_new` (`id`, `caseId`, `name`, `age`, `contact`, `statement`, `reliability`, `interviewDate`, `createdAt`) " +
                            "SELECT `id`, `caseId`, `name`, `age`, `contact`, `statement`, `reliability`, `interviewDate`, `createdAt` FROM `witnesses`");
                    database.execSQL("DROP TABLE `witnesses`");
                    database.execSQL("ALTER TABLE `witnesses_new` RENAME TO `witnesses`");
                    database.execSQL("CREATE INDEX IF NOT EXISTS `index_witnesses_caseId` ON `witnesses` (`caseId`)");

                    // 4. Reports
                    database.execSQL("CREATE TABLE IF NOT EXISTS `reports_new` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`caseId` INTEGER NOT NULL, " +
                            "`title` TEXT, " +
                            "`investigator` TEXT, " +
                            "`reportType` TEXT, " +
                            "`date` TEXT, " +
                            "`content` TEXT, " +
                            "`status` TEXT, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`caseId`) REFERENCES `cases`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)");
                    database.execSQL("INSERT INTO `reports_new` (`id`, `caseId`, `title`, `investigator`, `reportType`, `date`, `content`, `status`, `createdAt`) " +
                            "SELECT `id`, `caseId`, `title`, `investigator`, `reportType`, `date`, `content`, `status`, `createdAt` FROM `reports`");
                    database.execSQL("DROP TABLE `reports`");
                    database.execSQL("ALTER TABLE `reports_new` RENAME TO `reports`");
                    database.execSQL("CREATE INDEX IF NOT EXISTS `index_reports_caseId` ON `reports` (`caseId`)");

                    // 5. Board Tasks
                    database.execSQL("CREATE TABLE IF NOT EXISTS `board_tasks_new` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`caseId` INTEGER NOT NULL, " +
                            "`title` TEXT, " +
                            "`description` TEXT, " +
                            "`status` TEXT, " +
                            "`priority` TEXT, " +
                            "`photoUri` TEXT, " +
                            "`positionX` REAL NOT NULL, " +
                            "`positionY` REAL NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`caseId`) REFERENCES `cases`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)");
                    database.execSQL("INSERT INTO `board_tasks_new` (" +
                            "`id`, `caseId`, `title`, `description`, `status`, " +
                            "`priority`, `photoUri`, `positionX`, `positionY`, `createdAt`" +
                            ") SELECT " +
                            "`id`, `caseId`, `title`, `description`, `status`, " +
                            "`priority`, `photoUri`, `positionX`, `positionY`, `createdAt` " +
                            "FROM `board_tasks`");
                    database.execSQL("DROP TABLE `board_tasks`");
                    database.execSQL("ALTER TABLE `board_tasks_new` RENAME TO `board_tasks`");
                    database.execSQL("CREATE INDEX IF NOT EXISTS `index_board_tasks_caseId` ON `board_tasks` (`caseId`)");

                    // 6. Board Photos
                    database.execSQL("CREATE TABLE IF NOT EXISTS `board_photos_new` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`caseId` INTEGER NOT NULL, " +
                            "`imageUri` TEXT, " +
                            "`caption` TEXT, " +
                            "`positionX` REAL NOT NULL, " +
                            "`positionY` REAL NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`caseId`) REFERENCES `cases`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)");
                    database.execSQL("INSERT INTO `board_photos_new` (`id`, `caseId`, `imageUri`, `caption`, `positionX`, `positionY`, `createdAt`) " +
                            "SELECT `id`, `caseId`, `imageUri`, `caption`, `positionX`, `positionY`, `createdAt` FROM `board_photos`");
                    database.execSQL("DROP TABLE `board_photos`");
                    database.execSQL("ALTER TABLE `board_photos_new` RENAME TO `board_photos`");
                    database.execSQL("CREATE INDEX IF NOT EXISTS `index_board_photos_caseId` ON `board_photos` (`caseId`)");
                }
            };

    public static CaseDatabase getDatabase(Context context) {

        if (INSTANCE == null) {
            synchronized (CaseDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    CaseDatabase.class,
                                    "coldcase_database"
                            )
                            .addMigrations(
                                    MIGRATION_1_2,
                                    MIGRATION_2_3,
                                    MIGRATION_3_4,
                                    MIGRATION_4_5,
                                    MIGRATION_5_6,
                                    MIGRATION_6_7,
                                    MIGRATION_7_8,
                                    MIGRATION_8_9,
                                    MIGRATION_9_10
                            )
                            .build();
                }
            }
        }

        return INSTANCE;
    }
}

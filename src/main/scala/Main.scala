import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.DataFrame
import org.apache.spark.sql.functions._
import org.apache.spark.sql.SaveMode
import scala.io.Source

object Main {
    val pushdownSQL = "business_line = 'GCP Tech Non-Premium' OR business_line = 'GCP Tech Premium'";
    // val source = Source.fromFile("src/main/resources/cases.sql");
    val source = Source.fromResource("cases.sql");
    val target_table = "case_detail.t_case_details";
    
    val cases_SQL: String = try {
        source.mkString;
    } catch {
        case e: java.lang.Exception =>
            println("exception: " + e.getMessage());
            ""
    } finally {
        source.close();
    }
    
    // val cases_SQL: String = spark.read.format("text").to_string();

    val spark = SparkSession.builder
           .appName(this.getClass.getName)
           // .config("spark.hadoop.fs.gs.impl", "com.google.cloud.hadoop.fs.gcs.GoogleHadoopFileSystem")
           // .config("spark.hadoop.fs.AbstractFileSystem.gs.impl", "com.google.cloud.hadoop.fs.gcs.GoogleHadoopFS")
           .master("local[*]")
           .getOrCreate()    
    
    // val cases_SQL: String = spark.read.text("gs://hu-spark-jar-bucket/cases.sql").itoString();

    /**
    def readData(): DataFrame = {
        spark.read
           .format("bigquery")
           .option("parentProject", "concord-prod")
           .option("viewsEnabled", true)
           .option("table", "SELECT * FROM concord-prod.service_customerexperience_support.case_detail LIMIT 2")
           .load()
    }
    **/
    def dropTable(): Unit = {
        spark.read.format("bigquery")
          .option("parentProject", "zhaohu-test3").option("table", "DROP TABLE " + target_table).load;
    }

    def readData(): DataFrame = {
      // println("===" + cases_SQL);
      spark.read
           .format("bigquery")
           .option("parentProject", "concord-prod")
           .option("viewsEnabled", true)
           .option("table", cases_SQL)
           .load()
        

    }
    
    def main(args: Array[String]): Unit = {
        // val df = spark.read.format("bigquery")
           //  .option("parentProject", "concord-prod")
           // .option("table", "concord-prod.service_customerexperience_support.case_detail")
           // .load()
        // val df = spark.sql("""SELECT * FROM `concord-prod`.`service_customerexperience_support`.`case_detail` WHERE case_number = 62999387""");
        // dropTable();
        val df = readData();
        // output(df);
        // df.show();
        spark.stop();
    }

    def output(df: DataFrame): Unit = {
        // df.show()
        df.write.format("bigquery")
          .mode(SaveMode.Overwrite)
          //.option("temporaryGcsBucket", "gs://zhaohu-test3/temp")
          .option("writeMethod", "direct")
          .option("writeAtLeastOnce", "true")
          .option("parentProject", "zhaohu-test3")
          //.option("table", s"zhaohu-test3.customer_profile.customer_profile_structure")
          //.mode("overwrite") // or "append", "errorIfExists", "ignore"
          .save(target_table)
    }

}

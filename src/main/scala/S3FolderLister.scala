import software.amazon.awssdk.auth.credentials.{AwsBasicCredentials, AwsSessionCredentials, StaticCredentialsProvider}
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.{ListObjectsRequest, ListObjectsV2Request, ListObjectsV2Response}

import scala.jdk.CollectionConverters.ListHasAsScala

object S3FolderLister {
  private val accessKeyId: String = "accessKeyId"
  private val secretAccessKey: String = "secretAccessKey"
  private val sessionToken: Option[String] = Option(
    "sessionToken"
  )

  val s3: S3Client = {
    val credentialsProvider = sessionToken match {
      case Some(token) =>
        StaticCredentialsProvider.create(
          AwsSessionCredentials.create(accessKeyId, secretAccessKey, token)
        )
      case None =>
        StaticCredentialsProvider.create(
          AwsBasicCredentials.create(accessKeyId, secretAccessKey)
        )
    }
    S3Client
      .builder()
      .credentialsProvider(credentialsProvider)
      .build()
  }

  def listFolders(bucketName: String, prefix: String = ""): Seq[String] = {
    try {
      var continuationToken: Option[String] = None // Pagination continuation token
      var allFolders = Seq[String]() // Store all folder names

      do {
        val requestBuilder = ListObjectsV2Request.builder()
          .bucket(bucketName)
          .prefix(prefix)
          .maxKeys(1000) // Max number of keys per request (default is 1,000)

        continuationToken.foreach(requestBuilder.continuationToken) // Handle pagination

        val request = requestBuilder.build()

        // Perform S3 API list call
        val response: ListObjectsV2Response = s3.listObjectsV2(request)

        val folders = response.contents().asScala.map(_.key()).filterNot { e =>
          e.contains(".jpg") || e.contains(".xml") || e.contains(".pdf")
        }
          allFolders ++= folders

        // Update the continuation token for the next page (if any)
        continuationToken = Option(response.nextContinuationToken())
      } while (continuationToken.isDefined) // Keep paginating until no more results

      allFolders.map(_.replace("folder-path", "").replace("/",""))
    } catch {
      case e: Exception =>
        println(s"Error retrieving folders from S3 bucket: ${e.getMessage}")
        Seq.empty
    } finally {
      s3.close()
    }
  }

}

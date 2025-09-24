object Main {
  def main(args: Array[String]): Unit = {
    val bucketName = "bucket-name"

    val prefix = "folder-name"

    val folders = S3FolderLister.listFolders(bucketName, prefix)
    val ids= XMLKeys.getIds

    val notIn = folders.toList.diff(ids)
    notIn.foreach(el => println(s"$el,"))

    println(notIn.size)
  }
}

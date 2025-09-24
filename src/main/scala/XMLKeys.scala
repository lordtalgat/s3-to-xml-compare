import scala.xml.XML

object XMLKeys {
  private val xml = XML.loadFile("boom-book.xml")
  def getIds =
    (xml \\ "entry" \\ "id")
      .map(_.text)
      .toList
      .filter(_.contains("BOOM-"))
      .map(_.split("/").last.replace("BOOM-", ""))
}

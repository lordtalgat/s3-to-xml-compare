ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.15"

lazy val root = (project in file("."))
  .settings(
    name := "count-source-s3"
  )

libraryDependencies ++= Seq(
  "software.amazon.awssdk" % "s3" % "2.15.13",
  "org.scala-lang.modules" %% "scala-xml" % "2.1.0"
)

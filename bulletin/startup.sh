#!/bin/bash
cd /home/ec2-user
aws s3 cp s3://499bulletin-bucket/bulletin-0.0.1-SNAPSHOT.jar .
java -jar bulletin-0.0.1-SNAPSHOT.jar
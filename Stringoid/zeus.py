import subprocess
import os

mode='append'
topdir = '/data/common/apk_samples/googleplay-topapps_20180314'
exten = '.apk'

for dirpath, dirnames, files in os.walk(topdir):
    for name in files:
        if name.lower().endswith(exten):
            # Check if current catogary folder exist or not
            category_folder = os.getcwd() + '/' + os.path.basename(os.path.normpath(dirpath)) + '_' + mode
            if not os.path.exists(category_folder):
                os.makedirs(category_folder)

            os.chdir(category_folder)

            url_file = os.getcwd() + '/target/retrieved-urls/' + name + '_' + mode + '_interproc.json'
            if not os.path.exists(url_file):
                subprocess.call(['java','-cp','../stringoid-assembly-0.1.jar','com.ibm.stringoid.Main','-a',mode,'--lib','false','--ir-source','interproc','-u','false',dirpath + '/' + name])
                # If Stringoid failed to process, create an empty file
                if not os.path.exists(url_file):
                    with open(url_file, 'w'): pass
            else:
                print(url_file + ' exists!')
                
            os.chdir('..')
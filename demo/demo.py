from subprocess import call, DEVNULL
import os
import sys
import shutil

mode = 'constants'

# sys.argv[0] is this script
rtPath = sys.argv[1]
androidPath = sys.argv[2]
apkPath = sys.argv[3]

# Run Soot
print('Running Soot...')
with open('soot.txt', "w") as sootOutput:
    call(['java','-cp','com.dexaint.EECE571J-0.0.1-SNAPSHOT-jar-with-dependencies.jar','com.dexaint.EECE571J.FindSP','-cp', rtPath, '-android-jars', androidPath, '-process-dir', apkPath],stdout=sootOutput)
print('Soot done.')

# Run Stringoid
print('Running Stringoid...')
category_folder = os.getcwd() + '/' + os.path.basename(os.path.normpath(apkPath.replace(os.path.basename(apkPath), ''))) + '_' + mode
if not os.path.exists(category_folder):
    os.makedirs(category_folder)
os.chdir(category_folder)
            
call(['java','-cp','../stringoid-assembly-0.1.jar','com.ibm.stringoid.Main','-a',mode,'--lib','false','--ir-source','interproc','-u','false',apkPath], stdout=DEVNULL)

os.chdir('..')
print('Stringoid done.')

# Handle Stringoid output
print('Handling results...')

call(['java','-cp','com.dexaint.EECE571J-0.0.1-SNAPSHOT-jar-with-dependencies.jar','com.dexaint.EECE571J.CombineStringoid',os.getcwd(), 'soot.txt'],stdout=DEVNULL)

resultInput = open('soot_combined.txt', 'r')
line = resultInput.read()
if apkPath not in line:
    print("No User Authentication Scheme detected in " + apkPath + ".")
else:
    print("User Authentication Scheme(s) detected:")
    print(line)
    
print(resultInput.read())
resultInput.close()

# Clean all temporary files
os.remove('soot.txt')
os.remove('soot_combined.txt')
shutil.rmtree(category_folder)